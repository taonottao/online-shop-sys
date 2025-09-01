package com.ecommerce.common.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import cn.hutool.poi.excel.StyleSet;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Excel工具类
 * 提供Excel文件的读取、写入、导入导出等功能
 * 
 * @author ecommerce-system
 * @since 2024
 */
public class ExcelUtils {

    private static final Logger log = LoggerFactory.getLogger(ExcelUtils.class);

    // ==================== 常量定义 ====================

    /**
     * Excel文件扩展名
     */
    public static final String EXCEL_XLS = ".xls";
    public static final String EXCEL_XLSX = ".xlsx";

    /**
     * 默认工作表名称
     */
    public static final String DEFAULT_SHEET_NAME = "Sheet1";

    /**
     * 最大行数限制
     */
    public static final int MAX_ROWS = 100000;

    /**
     * 默认日期格式
     */
    public static final String DEFAULT_DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";

    /**
     * 缓存已解析的类字段信息
     */
    private static final Map<Class<?>, List<ExcelField>> fieldCache = new ConcurrentHashMap<>();

    // ==================== 内部类定义 ====================

    /**
     * Excel字段配置
     */
    public static class ExcelField {
        private String fieldName;
        private String columnName;
        private int columnIndex;
        private Class<?> fieldType;
        private String dateFormat;
        private boolean required;
        private String defaultValue;
        private Function<Object, String> formatter;
        private Function<String, Object> parser;
        
        // 构造方法
        public ExcelField() {}
        
        public ExcelField(String fieldName, String columnName) {
            this.fieldName = fieldName;
            this.columnName = columnName;
        }
        
        public ExcelField(String fieldName, String columnName, int columnIndex) {
            this.fieldName = fieldName;
            this.columnName = columnName;
            this.columnIndex = columnIndex;
        }
        
        // Getters and Setters
        public String getFieldName() { return fieldName; }
        public ExcelField setFieldName(String fieldName) { this.fieldName = fieldName; return this; }
        public String getColumnName() { return columnName; }
        public ExcelField setColumnName(String columnName) { this.columnName = columnName; return this; }
        public int getColumnIndex() { return columnIndex; }
        public ExcelField setColumnIndex(int columnIndex) { this.columnIndex = columnIndex; return this; }
        public Class<?> getFieldType() { return fieldType; }
        public ExcelField setFieldType(Class<?> fieldType) { this.fieldType = fieldType; return this; }
        public String getDateFormat() { return dateFormat; }
        public ExcelField setDateFormat(String dateFormat) { this.dateFormat = dateFormat; return this; }
        public boolean isRequired() { return required; }
        public ExcelField setRequired(boolean required) { this.required = required; return this; }
        public String getDefaultValue() { return defaultValue; }
        public ExcelField setDefaultValue(String defaultValue) { this.defaultValue = defaultValue; return this; }
        public Function<Object, String> getFormatter() { return formatter; }
        public ExcelField setFormatter(Function<Object, String> formatter) { this.formatter = formatter; return this; }
        public Function<String, Object> getParser() { return parser; }
        public ExcelField setParser(Function<String, Object> parser) { this.parser = parser; return this; }
    }

    /**
     * Excel导入结果
     */
    public static class ImportResult<T> {
        private List<T> successList;
        private List<ImportError> errorList;
        private int totalCount;
        private int successCount;
        private int errorCount;
        
        // 构造方法
        public ImportResult() {
            this.successList = new ArrayList<>();
            this.errorList = new ArrayList<>();
        }
        
        // Getters and Setters
        public List<T> getSuccessList() { return successList; }
        public void setSuccessList(List<T> successList) { this.successList = successList; }
        public List<ImportError> getErrorList() { return errorList; }
        public void setErrorList(List<ImportError> errorList) { this.errorList = errorList; }
        public int getTotalCount() { return totalCount; }
        public void setTotalCount(int totalCount) { this.totalCount = totalCount; }
        public int getSuccessCount() { return successCount; }
        public void setSuccessCount(int successCount) { this.successCount = successCount; }
        public int getErrorCount() { return errorCount; }
        public void setErrorCount(int errorCount) { this.errorCount = errorCount; }
        
        /**
         * 添加成功记录
         */
        public void addSuccess(T data) {
            successList.add(data);
            successCount++;
            totalCount++;
        }
        
        /**
         * 添加错误记录
         */
        public void addError(int rowIndex, String field, String message, Object value) {
            errorList.add(new ImportError(rowIndex, field, message, value));
            errorCount++;
            totalCount++;
        }
        
        /**
         * 是否有错误
         */
        public boolean hasErrors() {
            return errorCount > 0;
        }
        
        /**
         * 获取成功率
         */
        public double getSuccessRate() {
            return totalCount == 0 ? 0.0 : (double) successCount / totalCount * 100;
        }
    }

    /**
     * 导入错误信息
     */
    public static class ImportError {
        private int rowIndex;
        private String field;
        private String message;
        private Object value;
        
        // 构造方法
        public ImportError() {}
        
        public ImportError(int rowIndex, String field, String message, Object value) {
            this.rowIndex = rowIndex;
            this.field = field;
            this.message = message;
            this.value = value;
        }
        
        // Getters and Setters
        public int getRowIndex() { return rowIndex; }
        public void setRowIndex(int rowIndex) { this.rowIndex = rowIndex; }
        public String getField() { return field; }
        public void setField(String field) { this.field = field; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public Object getValue() { return value; }
        public void setValue(Object value) { this.value = value; }
        
        @Override
        public String toString() {
            return String.format("第%d行，字段[%s]：%s，值：%s", rowIndex + 1, field, message, value);
        }
    }

    /**
     * Excel样式配置
     */
    public static class ExcelStyle {
        private String headerBackgroundColor;
        private String headerFontColor;
        private boolean headerBold;
        private String dataBackgroundColor;
        private String dataFontColor;
        private boolean dataBold;
        private int fontSize;
        private String fontName;
        private boolean autoSizeColumn;
        
        // 构造方法
        public ExcelStyle() {
            this.headerBackgroundColor = "#4472C4";
            this.headerFontColor = "#FFFFFF";
            this.headerBold = true;
            this.dataBackgroundColor = "#FFFFFF";
            this.dataFontColor = "#000000";
            this.dataBold = false;
            this.fontSize = 12;
            this.fontName = "Arial";
            this.autoSizeColumn = true;
        }
        
        // Getters and Setters
        public String getHeaderBackgroundColor() { return headerBackgroundColor; }
        public ExcelStyle setHeaderBackgroundColor(String headerBackgroundColor) { this.headerBackgroundColor = headerBackgroundColor; return this; }
        public String getHeaderFontColor() { return headerFontColor; }
        public ExcelStyle setHeaderFontColor(String headerFontColor) { this.headerFontColor = headerFontColor; return this; }
        public boolean isHeaderBold() { return headerBold; }
        public ExcelStyle setHeaderBold(boolean headerBold) { this.headerBold = headerBold; return this; }
        public String getDataBackgroundColor() { return dataBackgroundColor; }
        public ExcelStyle setDataBackgroundColor(String dataBackgroundColor) { this.dataBackgroundColor = dataBackgroundColor; return this; }
        public String getDataFontColor() { return dataFontColor; }
        public ExcelStyle setDataFontColor(String dataFontColor) { this.dataFontColor = dataFontColor; return this; }
        public boolean isDataBold() { return dataBold; }
        public ExcelStyle setDataBold(boolean dataBold) { this.dataBold = dataBold; return this; }
        public int getFontSize() { return fontSize; }
        public ExcelStyle setFontSize(int fontSize) { this.fontSize = fontSize; return this; }
        public String getFontName() { return fontName; }
        public ExcelStyle setFontName(String fontName) { this.fontName = fontName; return this; }
        public boolean isAutoSizeColumn() { return autoSizeColumn; }
        public ExcelStyle setAutoSizeColumn(boolean autoSizeColumn) { this.autoSizeColumn = autoSizeColumn; return this; }
    }

    // ==================== 基础读取方法 ====================

    /**
     * 读取Excel文件
     * 
     * @param file      Excel文件
     * @param sheetName 工作表名称
     * @return 数据列表
     */
    public static List<List<Object>> readExcel(File file, String sheetName) {
        try {
            ExcelReader reader = ExcelUtil.getReader(file, sheetName);
            List<List<Object>> data = reader.read();
            reader.close();
            return data;
        } catch (Exception e) {
            log.error("读取Excel文件失败: {}", file.getName(), e);
            throw new RuntimeException("读取Excel文件失败", e);
        }
    }

    /**
     * 读取Excel文件（默认第一个工作表）
     * 
     * @param file Excel文件
     * @return 数据列表
     */
    public static List<List<Object>> readExcel(File file) {
        return readExcel(file, 0);
    }

    /**
     * 读取Excel文件
     * 
     * @param file       Excel文件
     * @param sheetIndex 工作表索引
     * @return 数据列表
     */
    public static List<List<Object>> readExcel(File file, int sheetIndex) {
        try {
            ExcelReader reader = ExcelUtil.getReader(file, sheetIndex);
            List<List<Object>> data = reader.read();
            reader.close();
            return data;
        } catch (Exception e) {
            log.error("读取Excel文件失败: {}", file.getName(), e);
            throw new RuntimeException("读取Excel文件失败", e);
        }
    }

    /**
     * 读取Excel文件为Map列表
     * 
     * @param file      Excel文件
     * @param sheetName 工作表名称
     * @param headerRow 标题行索引
     * @return Map列表
     */
    public static List<Map<String, Object>> readExcelAsMap(File file, String sheetName, int headerRow) {
        try {
            ExcelReader reader = ExcelUtil.getReader(file, sheetName);
            reader.setHeaderAlias(getHeaderAlias(reader, headerRow));
            List<Map<String, Object>> data = reader.readAll();
            reader.close();
            return data;
        } catch (Exception e) {
            log.error("读取Excel文件失败: {}", file.getName(), e);
            throw new RuntimeException("读取Excel文件失败", e);
        }
    }

    /**
     * 读取上传的Excel文件
     * 
     * @param file 上传文件
     * @return 数据列表
     */
    public static List<List<Object>> readUploadedExcel(MultipartFile file) {
        try {
            ExcelReader reader = ExcelUtil.getReader(file.getInputStream());
            List<List<Object>> data = reader.read();
            reader.close();
            return data;
        } catch (Exception e) {
            log.error("读取上传Excel文件失败: {}", file.getOriginalFilename(), e);
            throw new RuntimeException("读取上传Excel文件失败", e);
        }
    }

    // ==================== 对象转换方法 ====================

    /**
     * 读取Excel并转换为对象列表
     * 
     * @param file   Excel文件
     * @param clazz  目标类型
     * @param fields 字段配置
     * @param <T>    泛型类型
     * @return 导入结果
     */
    public static <T> ImportResult<T> readExcelToObjects(File file, Class<T> clazz, List<ExcelField> fields) {
        return readExcelToObjects(file, 0, clazz, fields, 0);
    }

    /**
     * 读取Excel并转换为对象列表
     * 
     * @param file       Excel文件
     * @param sheetIndex 工作表索引
     * @param clazz      目标类型
     * @param fields     字段配置
     * @param headerRow  标题行索引
     * @param <T>        泛型类型
     * @return 导入结果
     */
    public static <T> ImportResult<T> readExcelToObjects(File file, int sheetIndex, Class<T> clazz, 
                                                         List<ExcelField> fields, int headerRow) {
        ImportResult<T> result = new ImportResult<>();
        
        try {
            List<List<Object>> data = readExcel(file, sheetIndex);
            
            if (data.isEmpty()) {
                return result;
            }
            
            // 跳过标题行
            for (int i = headerRow + 1; i < data.size(); i++) {
                List<Object> row = data.get(i);
                
                try {
                    T obj = convertRowToObject(row, clazz, fields, i);
                    if (obj != null) {
                        result.addSuccess(obj);
                    }
                } catch (Exception e) {
                    result.addError(i, "", e.getMessage(), row);
                }
            }
            
        } catch (Exception e) {
            log.error("读取Excel转换对象失败", e);
            result.addError(0, "", "文件读取失败: " + e.getMessage(), null);
        }
        
        return result;
    }

    /**
     * 读取上传的Excel并转换为对象列表
     * 
     * @param file   上传文件
     * @param clazz  目标类型
     * @param fields 字段配置
     * @param <T>    泛型类型
     * @return 导入结果
     */
    public static <T> ImportResult<T> readUploadedExcelToObjects(MultipartFile file, Class<T> clazz, List<ExcelField> fields) {
        ImportResult<T> result = new ImportResult<>();
        
        try {
            List<List<Object>> data = readUploadedExcel(file);
            
            if (data.isEmpty()) {
                return result;
            }
            
            // 跳过标题行
            for (int i = 1; i < data.size(); i++) {
                List<Object> row = data.get(i);
                
                try {
                    T obj = convertRowToObject(row, clazz, fields, i);
                    if (obj != null) {
                        result.addSuccess(obj);
                    }
                } catch (Exception e) {
                    result.addError(i, "", e.getMessage(), row);
                }
            }
            
        } catch (Exception e) {
            log.error("读取上传Excel转换对象失败", e);
            result.addError(0, "", "文件读取失败: " + e.getMessage(), null);
        }
        
        return result;
    }

    /**
     * 将行数据转换为对象
     */
    private static <T> T convertRowToObject(List<Object> row, Class<T> clazz, List<ExcelField> fields, int rowIndex) {
        try {
            T obj = clazz.newInstance();
            
            for (ExcelField field : fields) {
                int columnIndex = field.getColumnIndex();
                
                if (columnIndex >= 0 && columnIndex < row.size()) {
                    Object cellValue = row.get(columnIndex);
                    Object convertedValue = convertCellValue(cellValue, field, rowIndex);
                    
                    if (convertedValue != null) {
                        ReflectUtil.setFieldValue(obj, field.getFieldName(), convertedValue);
                    } else if (field.isRequired()) {
                        throw new RuntimeException(String.format("必填字段[%s]不能为空", field.getColumnName()));
                    }
                }
            }
            
            return obj;
            
        } catch (Exception e) {
            throw new RuntimeException("转换对象失败: " + e.getMessage(), e);
        }
    }

    /**
     * 转换单元格值
     */
    private static Object convertCellValue(Object cellValue, ExcelField field, int rowIndex) {
        if (cellValue == null || StrUtil.isBlank(cellValue.toString())) {
            return StrUtil.isNotBlank(field.getDefaultValue()) ? field.getDefaultValue() : null;
        }
        
        String strValue = cellValue.toString().trim();
        
        // 使用自定义解析器
        if (field.getParser() != null) {
            return field.getParser().apply(strValue);
        }
        
        // 根据字段类型转换
        Class<?> fieldType = field.getFieldType();
        
        try {
            if (fieldType == String.class) {
                return strValue;
            } else if (fieldType == Integer.class || fieldType == int.class) {
                return Integer.valueOf(strValue);
            } else if (fieldType == Long.class || fieldType == long.class) {
                return Long.valueOf(strValue);
            } else if (fieldType == Double.class || fieldType == double.class) {
                return Double.valueOf(strValue);
            } else if (fieldType == BigDecimal.class) {
                return new BigDecimal(strValue);
            } else if (fieldType == Boolean.class || fieldType == boolean.class) {
                return Boolean.valueOf(strValue);
            } else if (fieldType == Date.class) {
                String dateFormat = StrUtil.isNotBlank(field.getDateFormat()) ? field.getDateFormat() : DEFAULT_DATE_FORMAT;
                return DateUtil.parse(strValue, dateFormat);
            } else if (fieldType == LocalDate.class) {
                return DateUtil.parseLocalDateTime(strValue).toLocalDate();
            } else if (fieldType == LocalDateTime.class) {
                return DateUtil.parseLocalDateTime(strValue);
            } else {
                return strValue;
            }
        } catch (Exception e) {
            throw new RuntimeException(String.format("字段[%s]值转换失败: %s", field.getColumnName(), e.getMessage()));
        }
    }

    // ==================== 基础写入方法 ====================

    /**
     * 写入Excel文件
     * 
     * @param data     数据列表
     * @param filePath 文件路径
     * @param headers  标题行
     */
    public static void writeExcel(List<List<Object>> data, String filePath, List<String> headers) {
        writeExcel(data, filePath, headers, DEFAULT_SHEET_NAME);
    }

    /**
     * 写入Excel文件
     * 
     * @param data      数据列表
     * @param filePath  文件路径
     * @param headers   标题行
     * @param sheetName 工作表名称
     */
    public static void writeExcel(List<List<Object>> data, String filePath, List<String> headers, String sheetName) {
        try {
            ExcelWriter writer = ExcelUtil.getWriter(filePath, sheetName);
            
            // 写入标题
            if (CollUtil.isNotEmpty(headers)) {
                writer.writeHeadRow(headers);
            }
            
            // 写入数据
            if (CollUtil.isNotEmpty(data)) {
                writer.write(data);
            }
            
            writer.close();
            
        } catch (Exception e) {
            log.error("写入Excel文件失败: {}", filePath, e);
            throw new RuntimeException("写入Excel文件失败", e);
        }
    }

    /**
     * 将对象列表写入Excel文件
     * 
     * @param dataList  对象列表
     * @param filePath  文件路径
     * @param fields    字段配置
     * @param sheetName 工作表名称
     * @param <T>       泛型类型
     */
    public static <T> void writeObjectsToExcel(List<T> dataList, String filePath, List<ExcelField> fields, String sheetName) {
        try {
            ExcelWriter writer = ExcelUtil.getWriter(filePath, sheetName);
            
            // 写入标题
            List<String> headers = fields.stream()
                    .map(ExcelField::getColumnName)
                    .collect(Collectors.toList());
            writer.writeHeadRow(headers);
            
            // 写入数据
            if (CollUtil.isNotEmpty(dataList)) {
                for (T obj : dataList) {
                    List<Object> row = convertObjectToRow(obj, fields);
                    writer.writeRow(row);
                }
            }
            
            writer.close();
            
        } catch (Exception e) {
            log.error("写入对象到Excel文件失败: {}", filePath, e);
            throw new RuntimeException("写入对象到Excel文件失败", e);
        }
    }

    /**
     * 将对象转换为行数据
     */
    private static <T> List<Object> convertObjectToRow(T obj, List<ExcelField> fields) {
        List<Object> row = new ArrayList<>();
        
        for (ExcelField field : fields) {
            Object value = ReflectUtil.getFieldValue(obj, field.getFieldName());
            
            // 使用自定义格式化器
            if (field.getFormatter() != null) {
                row.add(field.getFormatter().apply(value));
            } else {
                row.add(formatCellValue(value, field));
            }
        }
        
        return row;
    }

    /**
     * 格式化单元格值
     */
    private static Object formatCellValue(Object value, ExcelField field) {
        if (value == null) {
            return "";
        }
        
        if (value instanceof Date) {
            String dateFormat = StrUtil.isNotBlank(field.getDateFormat()) ? field.getDateFormat() : DEFAULT_DATE_FORMAT;
            return DateUtil.format((Date) value, dateFormat);
        } else if (value instanceof LocalDate) {
            return ((LocalDate) value).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        } else if (value instanceof LocalDateTime) {
            String dateFormat = StrUtil.isNotBlank(field.getDateFormat()) ? field.getDateFormat() : DEFAULT_DATE_FORMAT;
            return DateUtil.format((LocalDateTime) value, dateFormat);
        } else {
            return value.toString();
        }
    }

    // ==================== 导出到响应流 ====================

    /**
     * 导出Excel到HTTP响应
     * 
     * @param dataList  数据列表
     * @param fields    字段配置
     * @param fileName  文件名
     * @param sheetName 工作表名称
     * @param response  HTTP响应
     * @param <T>       泛型类型
     */
    public static <T> void exportToResponse(List<T> dataList, List<ExcelField> fields, String fileName, 
                                           String sheetName, HttpServletResponse response) {
        try {
            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("UTF-8");
            
            String encodedFileName = URLEncoder.encode(fileName, "UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=" + encodedFileName + EXCEL_XLSX);
            
            // 创建Excel写入器
            ExcelWriter writer = ExcelUtil.getWriter(true);
            writer.renameSheet(sheetName);
            
            // 写入标题
            List<String> headers = fields.stream()
                    .map(ExcelField::getColumnName)
                    .collect(Collectors.toList());
            writer.writeHeadRow(headers);
            
            // 写入数据
            if (CollUtil.isNotEmpty(dataList)) {
                for (T obj : dataList) {
                    List<Object> row = convertObjectToRow(obj, fields);
                    writer.writeRow(row);
                }
            }
            
            // 输出到响应流
            writer.flush(response.getOutputStream());
            writer.close();
            
        } catch (Exception e) {
            log.error("导出Excel到响应失败: {}", fileName, e);
            throw new RuntimeException("导出Excel失败", e);
        }
    }

    /**
     * 导出简单数据到HTTP响应
     * 
     * @param dataList  数据列表
     * @param headers   标题行
     * @param fileName  文件名
     * @param sheetName 工作表名称
     * @param response  HTTP响应
     */
    public static void exportSimpleToResponse(List<List<Object>> dataList, List<String> headers, String fileName, 
                                             String sheetName, HttpServletResponse response) {
        try {
            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("UTF-8");
            
            String encodedFileName = URLEncoder.encode(fileName, "UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=" + encodedFileName + EXCEL_XLSX);
            
            // 创建Excel写入器
            ExcelWriter writer = ExcelUtil.getWriter(true);
            writer.renameSheet(sheetName);
            
            // 写入标题
            if (CollUtil.isNotEmpty(headers)) {
                writer.writeHeadRow(headers);
            }
            
            // 写入数据
            if (CollUtil.isNotEmpty(dataList)) {
                writer.write(dataList);
            }
            
            // 输出到响应流
            writer.flush(response.getOutputStream());
            writer.close();
            
        } catch (Exception e) {
            log.error("导出简单Excel到响应失败: {}", fileName, e);
            throw new RuntimeException("导出Excel失败", e);
        }
    }

    // ==================== 模板相关方法 ====================

    /**
     * 创建Excel模板
     * 
     * @param fields    字段配置
     * @param filePath  文件路径
     * @param sheetName 工作表名称
     */
    public static void createTemplate(List<ExcelField> fields, String filePath, String sheetName) {
        try {
            ExcelWriter writer = ExcelUtil.getWriter(filePath, sheetName);
            
            // 写入标题
            List<String> headers = fields.stream()
                    .map(field -> field.getColumnName() + (field.isRequired() ? "*" : ""))
                    .collect(Collectors.toList());
            writer.writeHeadRow(headers);
            
            // 设置样式
            StyleSet style = writer.getStyleSet();
            style.getHeadCellStyle().setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            style.getHeadCellStyle().setFillPattern(FillPatternType.SOLID_FOREGROUND);
            
            writer.close();
            
        } catch (Exception e) {
            log.error("创建Excel模板失败: {}", filePath, e);
            throw new RuntimeException("创建Excel模板失败", e);
        }
    }

    /**
     * 导出模板到HTTP响应
     * 
     * @param fields   字段配置
     * @param fileName 文件名
     * @param response HTTP响应
     */
    public static void exportTemplateToResponse(List<ExcelField> fields, String fileName, HttpServletResponse response) {
        try {
            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("UTF-8");
            
            String encodedFileName = URLEncoder.encode(fileName + "_模板", "UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=" + encodedFileName + EXCEL_XLSX);
            
            // 创建Excel写入器
            ExcelWriter writer = ExcelUtil.getWriter(true);
            writer.renameSheet("模板");
            
            // 写入标题
            List<String> headers = fields.stream()
                    .map(field -> field.getColumnName() + (field.isRequired() ? "*" : ""))
                    .collect(Collectors.toList());
            writer.writeHeadRow(headers);
            
            // 设置样式
            StyleSet style = writer.getStyleSet();
            style.getHeadCellStyle().setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            style.getHeadCellStyle().setFillPattern(FillPatternType.SOLID_FOREGROUND);
            
            // 输出到响应流
            writer.flush(response.getOutputStream());
            writer.close();
            
        } catch (Exception e) {
            log.error("导出Excel模板到响应失败: {}", fileName, e);
            throw new RuntimeException("导出Excel模板失败", e);
        }
    }

    // ==================== 工具方法 ====================

    /**
     * 验证Excel文件格式
     * 
     * @param fileName 文件名
     * @return 是否为Excel文件
     */
    public static boolean isExcelFile(String fileName) {
        if (StrUtil.isBlank(fileName)) {
            return false;
        }
        
        String lowerName = fileName.toLowerCase();
        return lowerName.endsWith(EXCEL_XLS) || lowerName.endsWith(EXCEL_XLSX);
    }

    /**
     * 验证上传的Excel文件
     * 
     * @param file 上传文件
     * @return 验证结果
     */
    public static boolean validateUploadedExcel(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return false;
        }
        
        String fileName = file.getOriginalFilename();
        if (!isExcelFile(fileName)) {
            return false;
        }
        
        // 检查文件大小（默认最大10MB）
        long maxSize = 10 * 1024 * 1024;
        if (file.getSize() > maxSize) {
            return false;
        }
        
        return true;
    }

    /**
     * 获取Excel文件的工作表名称列表
     * 
     * @param file Excel文件
     * @return 工作表名称列表
     */
    public static List<String> getSheetNames(File file) {
        List<String> sheetNames = new ArrayList<>();
        
        try {
            Workbook workbook = WorkbookFactory.create(file);
            
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                sheetNames.add(workbook.getSheetName(i));
            }
            
            workbook.close();
            
        } catch (Exception e) {
            log.error("获取Excel工作表名称失败", e);
        }
        
        return sheetNames;
    }

    /**
     * 获取Excel文件的行数
     * 
     * @param file       Excel文件
     * @param sheetIndex 工作表索引
     * @return 行数
     */
    public static int getRowCount(File file, int sheetIndex) {
        try {
            ExcelReader reader = ExcelUtil.getReader(file, sheetIndex);
            int rowCount = reader.getRowCount();
            reader.close();
            return rowCount;
        } catch (Exception e) {
            log.error("获取Excel行数失败", e);
            return 0;
        }
    }

    /**
     * 获取标题别名映射
     */
    private static Map<String, String> getHeaderAlias(ExcelReader reader, int headerRow) {
        Map<String, String> headerAlias = new HashMap<>();
        
        try {
            List<Object> headers = reader.readRow(headerRow);
            
            for (int i = 0; i < headers.size(); i++) {
                Object header = headers.get(i);
                if (header != null) {
                    headerAlias.put(i + "", header.toString());
                }
            }
            
        } catch (Exception e) {
            log.warn("获取标题别名失败", e);
        }
        
        return headerAlias;
    }

    /**
     * 根据类自动生成字段配置
     * 
     * @param clazz 目标类
     * @return 字段配置列表
     */
    public static List<ExcelField> generateFieldsFromClass(Class<?> clazz) {
        List<ExcelField> fields = fieldCache.get(clazz);
        
        if (fields == null) {
            fields = new ArrayList<>();
            Field[] declaredFields = clazz.getDeclaredFields();
            
            for (int i = 0; i < declaredFields.length; i++) {
                Field field = declaredFields[i];
                
                // 跳过静态字段和序列化字段
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers()) || 
                    "serialVersionUID".equals(field.getName())) {
                    continue;
                }
                
                ExcelField excelField = new ExcelField()
                        .setFieldName(field.getName())
                        .setColumnName(field.getName())
                        .setColumnIndex(i)
                        .setFieldType(field.getType());
                
                fields.add(excelField);
            }
            
            fieldCache.put(clazz, fields);
        }
        
        return new ArrayList<>(fields);
    }

    /**
     * 清理字段缓存
     */
    public static void clearFieldCache() {
        fieldCache.clear();
    }

    /**
     * 创建字段配置构建器
     * 
     * @return 字段配置构建器
     */
    public static ExcelFieldBuilder fieldBuilder() {
        return new ExcelFieldBuilder();
    }

    /**
     * Excel字段配置构建器
     */
    public static class ExcelFieldBuilder {
        private List<ExcelField> fields = new ArrayList<>();
        
        public ExcelFieldBuilder field(String fieldName, String columnName) {
            fields.add(new ExcelField(fieldName, columnName, fields.size()));
            return this;
        }
        
        public ExcelFieldBuilder field(String fieldName, String columnName, Class<?> fieldType) {
            ExcelField field = new ExcelField(fieldName, columnName, fields.size());
            field.setFieldType(fieldType);
            fields.add(field);
            return this;
        }
        
        public ExcelFieldBuilder requiredField(String fieldName, String columnName) {
            ExcelField field = new ExcelField(fieldName, columnName, fields.size());
            field.setRequired(true);
            fields.add(field);
            return this;
        }
        
        public ExcelFieldBuilder dateField(String fieldName, String columnName, String dateFormat) {
            ExcelField field = new ExcelField(fieldName, columnName, fields.size());
            field.setFieldType(Date.class);
            field.setDateFormat(dateFormat);
            fields.add(field);
            return this;
        }
        
        public List<ExcelField> build() {
            return new ArrayList<>(fields);
        }
    }

    // ==================== 业务相关方法 ====================

    /**
     * 导出用户列表
     * 
     * @param userList 用户列表
     * @param response HTTP响应
     */
    public static void exportUserList(List<?> userList, HttpServletResponse response) {
        List<ExcelField> fields = fieldBuilder()
                .field("id", "用户ID")
                .field("username", "用户名")
                .field("email", "邮箱")
                .field("phone", "手机号")
                .field("status", "状态")
                .dateField("createTime", "创建时间", "yyyy-MM-dd HH:mm:ss")
                .build();
        
        exportToResponse(userList, fields, "用户列表", "用户数据", response);
    }

    /**
     * 导出商品列表
     * 
     * @param productList 商品列表
     * @param response    HTTP响应
     */
    public static void exportProductList(List<?> productList, HttpServletResponse response) {
        List<ExcelField> fields = fieldBuilder()
                .field("id", "商品ID")
                .field("name", "商品名称")
                .field("categoryName", "分类")
                .field("price", "价格")
                .field("stock", "库存")
                .field("status", "状态")
                .dateField("createTime", "创建时间", "yyyy-MM-dd HH:mm:ss")
                .build();
        
        exportToResponse(productList, fields, "商品列表", "商品数据", response);
    }

    /**
     * 导出订单列表
     * 
     * @param orderList 订单列表
     * @param response  HTTP响应
     */
    public static void exportOrderList(List<?> orderList, HttpServletResponse response) {
        List<ExcelField> fields = fieldBuilder()
                .field("orderNo", "订单号")
                .field("username", "用户名")
                .field("totalAmount", "订单金额")
                .field("status", "订单状态")
                .field("paymentMethod", "支付方式")
                .dateField("createTime", "下单时间", "yyyy-MM-dd HH:mm:ss")
                .dateField("payTime", "支付时间", "yyyy-MM-dd HH:mm:ss")
                .build();
        
        exportToResponse(orderList, fields, "订单列表", "订单数据", response);
    }

    /**
     * 导出商品导入模板
     * 
     * @param response HTTP响应
     */
    public static void exportProductImportTemplate(HttpServletResponse response) {
        List<ExcelField> fields = fieldBuilder()
                .requiredField("name", "商品名称")
                .requiredField("categoryId", "分类ID")
                .requiredField("price", "价格")
                .requiredField("stock", "库存")
                .field("description", "商品描述")
                .field("images", "商品图片")
                .build();
        
        exportTemplateToResponse(fields, "商品导入模板", response);
    }

    /**
     * 导出用户导入模板
     * 
     * @param response HTTP响应
     */
    public static void exportUserImportTemplate(HttpServletResponse response) {
        List<ExcelField> fields = fieldBuilder()
                .requiredField("username", "用户名")
                .requiredField("email", "邮箱")
                .field("phone", "手机号")
                .field("realName", "真实姓名")
                .field("gender", "性别")
                .build();
        
        exportTemplateToResponse(fields, "用户导入模板", response);
    }
}