package com.qin.switch705.utils;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.builder.ExcelWriterBuilder;
import com.alibaba.excel.write.builder.ExcelWriterSheetBuilder;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import org.springframework.util.StringUtils;

import java.io.File;
import java.util.Collections;
import java.util.List;
public class ExcelUtil {
    public static <T> void writeToExcel(String filePath, List<T> data, Class<T> head, String sheetName) {
        if (data == null || data.isEmpty()) {
            return;
        }

        try {
            File file = new File(filePath);
            File parentDir = file.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs(); //递归创建所有不存在的父目录
            }
            boolean fileExists = file.exists();

            ExcelWriterBuilder writerBuilder = EasyExcel.write(filePath, head)
                    .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy());

            if (fileExists) {

                List<T> existingData = readExcel(filePath, head);
                existingData.addAll(data);
                data = existingData;
            }
            ExcelWriterSheetBuilder sheetBuilder = writerBuilder.sheet(StringUtils.hasText(sheetName) ? sheetName : "Sheet1");
            sheetBuilder.doWrite(data);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private static <T> List<T> readExcel(String filePath, Class<T> head) {
        try {
            return EasyExcel.read(filePath, head, null).sheet().doReadSync();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}