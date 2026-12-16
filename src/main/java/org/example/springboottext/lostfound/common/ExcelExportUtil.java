package org.example.springboottext.lostfound.common;

import com.alibaba.excel.EasyExcel;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

// 导出 Excel 的公共出口：响应头、文件名编码、写文件都收在这里，Controller 只负责取数据
public final class ExcelExportUtil {

    private ExcelExportUtil() {
    }

    /**
     * 把 list 写成 xlsx 直接写到响应流里。
     *
     * @param fileName 不带扩展名的中文文件名，内部会做 URL 编码
     * @param sheetName Excel 里工作表的名字
     * @param clazz    带 @ExcelProperty 注解的实体类型，决定表头和列顺序
     */
    public static <T> void write(HttpServletResponse response, String fileName, String sheetName,
                                  Class<T> clazz, List<T> list) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        // 中文文件名必须编码，空格要还原成 %20，否则部分浏览器会截断文件名
        String encoded = URLEncoder.encode(fileName, "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + encoded + ".xlsx");
        EasyExcel.write(response.getOutputStream(), clazz)
                .sheet(sheetName)
                .doWrite(list);
    }
}
