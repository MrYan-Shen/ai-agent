package com.hechang.aiagent.tools;

import cn.hutool.core.io.FileUtil;
import com.hechang.aiagent.constant.FileConstant;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

/**
 * 文件操作工具类（提供文件读写功能）
 */
public class FileOperationTool {

    private static final String FILE_DIR = FileConstant.SAVE_FILE_PATH + "/file";

    /**
     * 读取文件内容
     * @param fileName 要读取的文件名
     * @return 文件内容，如果读取失败则返回错误信息
     */
    @Tool(description = "Read content from a file")
    public String readFile(@ToolParam(description = "Name of a file to read") String fileName) {
        String filePath = FILE_DIR + "/" + fileName;
        try {
            return FileUtil.readUtf8String(filePath);
        } catch (Exception e) {
            return "Error reading file: " + e.getMessage();
        }
    }

    /**
     * 写入内容到文件

     * @param fileName 要写入的文件名
     * @param content  要写入的文件内容
     * @return 操作结果，成功返回成功信息，失败返回错误信息
     */
    @Tool(description = "Read content from a file")
    public String writeFile(@ToolParam(description = "Name of the file to write") String fileName,
                            @ToolParam(description = "Content to write to the file") String content) {
        String filePath = FILE_DIR + "/" + fileName;

        try {
            // 确保目录存在
            FileUtil.mkdir(FILE_DIR);
            // 写入文件内容
            FileUtil.writeUtf8String(content, filePath);
            return "File written successfully to" + filePath;
        } catch (Exception e) {
            return "Error reading file: " + e.getMessage();
        }
    }
}
