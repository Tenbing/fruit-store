package com.qiuhe;

import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.tools.ToolProvider;
import com.qiuhe.generator.domain.GenTable;
import com.qiuhe.generator.domain.GenTableColumn;
import com.qiuhe.generator.util.VelocityInitializer;
import com.qiuhe.generator.util.VelocityUtils;
import org.apache.velocity.app.Velocity;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class GeneratorTest {
    @ParameterizedTest
    @ValueSource(strings = {"crud", "tree", "sub"})
    void compilesGeneratedModule(String category, @TempDir Path dir) throws Exception {
        GenTable table = table("Sample", category);
        if (table.isSub()) {
            GenTable detail = table("Detail", "crud");
            detail.getColumns().add(column("sample_id", "sampleId", "Long"));
            table.setSubTable(detail);
            table.setSubTableName(detail.getTableName());
            table.setSubTableFkName("sample_id");
        }
        VelocityInitializer.initVelocity();
        var context = VelocityUtils.prepareContext(table);
        var args = new ArrayList<>(List.of("-processor", "lombok.launch.AnnotationProcessorHider$AnnotationProcessor", "-encoding", "UTF-8", "-d", dir.toString()));
        for (String path : VelocityUtils.getTemplateList(table)) {
            if (!path.endsWith(".java.vm") && !path.endsWith(".xml.vm")) {
                continue;
            }
            var output = new StringWriter();
            Velocity.getTemplate(path, "UTF-8").merge(context, output);
            String source = output.toString();
            assertFalse(source.contains("${"), source);
            if (path.endsWith(".xml.vm")) {
                assertTrue(source.contains("#{filter.title}"), source);
                continue;
            }
            if (path.endsWith("domain.java.vm")) {
                assertTrue(source.contains("@Schema(description = "), source);
            }
            if (path.endsWith("controller.java.vm")) {
                assertTrue(source.contains("@Tag(name = "), source);
                assertTrue(source.contains("@Operation(summary = "), source);
            }
            if (path.endsWith("/domain.java.vm")) {
                assertTrue(source.contains("@Version"), source);
                assertTrue(source.contains("excludeProperty = {\"createBy\""), source);
            }
            Path file = dir.resolve(VelocityUtils.getFileName(path, table));
            Files.createDirectories(file.getParent());
            Files.writeString(file, source);
            args.add(file.toString());
        }
        assertEquals(0, ToolProvider.getSystemJavaCompiler().run(null, null, null, args.toArray(String[]::new)));
    }

    private GenTable table(String name, String category) {
        GenTable table = new GenTable();
        table.setTableName("t_" + name.toLowerCase());
        table.setClassName(name);
        table.setBusinessName("sample");
        table.setModuleName("test");
        table.setPackageName("com.qiuhe.test");
        table.setFunctionName(name);
        table.setFunctionAuthor("test");
        table.setTplCategory(category);
        table.setOptions("{}");
        table.setFormColNum(1);
        GenTableColumn id = column("id", "id", "Long");
        id.setIsPk("1");
        id.setIsIncrement("1");
        table.setPkColumn(id);
        GenTableColumn title = column("title", "title", "String");
        title.setColumnComment("名称 \"测试\"\\示例\n说明");
        title.setIsList("1");
        title.setIsQuery("1");
        title.setQueryType("LIKE");
        table.setColumns(new ArrayList<>(List.of(id, title, column("version", "version", "Integer"))));
        return table;
    }

    private GenTableColumn column(String name, String field, String type) {
        GenTableColumn column = new GenTableColumn();
        column.setColumnName(name);
        column.setColumnComment(name);
        column.setJavaField(field);
        column.setJavaType(type);
        return column;
    }
}
