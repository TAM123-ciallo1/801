package com.qin.switch705.domain;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;

@ContentRowHeight(20)
@HeadRowHeight(25)
@ColumnWidth(30)
public class DeviceData {
    @ExcelProperty("JSON数据（二维码内容）")
    private String jsonData;

    @ExcelProperty("显示文本（标签文字）")
    private String displayText;


    public DeviceData() {}


    public DeviceData(String jsonData, String displayText) {
        this.jsonData = jsonData;
        this.displayText = displayText;
    }
    public String getJsonData() {
        return jsonData;
    }

    public void setJsonData(String jsonData) {
        this.jsonData = jsonData;
    }

    public String getDisplayText() {
        return displayText;
    }

    public void setDisplayText(String displayText) {
        this.displayText = displayText;
    }

    @Override
    public String toString() {
        return "DeviceData{" +
                "jsonData='" + jsonData + '\'' +
                ", displayText='" + displayText + '\'' +
                '}';
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        DeviceData that = (DeviceData) o;

        if (jsonData != null ? !jsonData.equals(that.jsonData) : that.jsonData != null) return false;
        return displayText != null ? displayText.equals(that.displayText) : that.displayText == null;
    }

    @Override
    public int hashCode() {
        int result = jsonData != null ? jsonData.hashCode() : 0;
        result = 31 * result + (displayText != null ? displayText.hashCode() : 0);
        return result;
    }
}