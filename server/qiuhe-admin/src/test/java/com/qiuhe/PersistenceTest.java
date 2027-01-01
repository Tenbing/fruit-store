package com.qiuhe;

import java.util.List;
import javax.sql.DataSource;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfiguration;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.pagehelper.PageHelper;
import com.qiuhe.common.core.domain.BaseEntity;
import com.qiuhe.framework.config.MyBatisPlusConfig;
import com.qiuhe.framework.handler.MyBatisPlusMetaObjectHandler;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.PropertiesPropertySource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import static org.junit.jupiter.api.Assertions.*;

class PersistenceTest {
    @TableName("test_item")
    public static class Item extends BaseEntity {
        @TableId
        public Long id;
        public String title;
        @Version
        public Integer version = 0;
    }

    interface ItemMapper extends BaseMapper<Item> {
        @Select("select * from test_item order by id")
        List<Item> ordered();
    }

    private static final AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
    private static ItemMapper mapper;
    private static JdbcTemplate jdbc;

    @BeforeAll
    static void start() {
        YamlPropertiesFactoryBean yaml = new YamlPropertiesFactoryBean();
        yaml.setResources(new ClassPathResource("application.yml"), new ClassPathResource("application-test.yml"));
        context.getEnvironment().getPropertySources().addFirst(new PropertiesPropertySource("test", yaml.getObject()));
        String url = context.getEnvironment().getRequiredProperty("spring.datasource.url");
        context.registerBean(SingleConnectionDataSource.class, () -> new SingleConnectionDataSource(url, true));
        context.register(MyBatisPlusConfig.class, MyBatisPlusMetaObjectHandler.class, MybatisPlusAutoConfiguration.class);
        context.refresh();
        var config = context.getBean(SqlSessionFactory.class).getConfiguration();
        assertTrue(config.hasStatement("com.qiuhe.system.mapper.SysUserMapper.selectUserList"));
        config.addMapper(ItemMapper.class);
        mapper = context.getBean(SqlSessionTemplate.class).getMapper(ItemMapper.class);
        jdbc = new JdbcTemplate(context.getBean(DataSource.class));
        jdbc.execute("""
                create table test_item (
                    id bigint auto_increment primary key, title varchar(64), version int,
                    create_by varchar(64), create_time timestamp, update_by varchar(64),
                    update_time timestamp, remark varchar(128)
                )
                """);
    }

    @AfterAll
    static void close() {
        context.close();
    }

    @BeforeEach
    void reset() {
        jdbc.execute("truncate table test_item");
    }

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
        PageHelper.clearPage();
    }

    private Item insert(String title) {
        Item item = new Item();
        item.title = title;
        item.setCreateBy("client");
        assertEquals(1, mapper.insert(item));
        assertNotNull(item.id);
        return item;
    }

    @Test
    void fillsAuditFieldsAndRejectsStaleUpdates() {
        Item item = insert("original");
        Item stale = mapper.selectById(item.id);
        assertEquals("system", stale.getCreateBy());
        assertNotNull(stale.getCreateTime());
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("editor", null, List.of()));
        item.title = "changed";
        item.setCreateBy("client");
        assertEquals(1, mapper.updateById(item));
        assertEquals(0, mapper.updateById(stale));
        Item saved = mapper.selectById(item.id);
        assertEquals(1, saved.version);
        assertEquals("changed", saved.title);
        assertEquals("system", saved.getCreateBy());
        assertEquals("editor", saved.getUpdateBy());
        assertNotNull(saved.getUpdateTime());
    }

    @Test
    void pagePluginsDoNotApplyTwice() {
        insert("one");
        insert("two");
        insert("three");
        Page<Item> page = mapper.selectPage(new Page<>(2, 1), Wrappers.<Item>query().orderByAsc("id"));
        assertEquals(3, page.getTotal());
        assertEquals(1, page.getRecords().size());
        assertEquals("two", page.getRecords().get(0).title);
        PageHelper.startPage(2, 1, "id asc");
        List<Item> oldPage = mapper.ordered();
        assertEquals(3, new com.github.pagehelper.PageInfo<>(oldPage).getTotal());
        assertEquals("two", oldPage.get(0).title);
        assertEquals(3, mapper.ordered().size());
    }

    @Test
    void blocksUnfilteredWritesOnly() {
        Item item = insert("original");
        var update = Wrappers.<Item>update().set("title", "changed");
        var updateError = assertThrows(RuntimeException.class, () -> mapper.update(null, update));
        assertTrue(updateError.getMessage().contains("Prohibition of table update"), updateError::getMessage);
        var deleteError = assertThrows(RuntimeException.class, () -> mapper.delete(Wrappers.emptyWrapper()));
        assertTrue(deleteError.getMessage().contains("Prohibition of full table deletion"), deleteError::getMessage);
        assertEquals("original", mapper.selectById(item.id).title);
        assertEquals(1, mapper.deleteById(item.id));
    }
}
