package com.campus.erp.exam;

import java.util.List;

public class ExamColumnDetectionDTO {

    private String source;
    private List<String> columns;
    private List<List<String>> sampleRows;

    public ExamColumnDetectionDTO() {}

    public ExamColumnDetectionDTO(String source, List<String> columns, List<List<String>> sampleRows) {
        this.source = source;
        this.columns = columns;
        this.sampleRows = sampleRows;
    }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public List<String> getColumns() { return columns; }
    public void setColumns(List<String> columns) { this.columns = columns; }

    public List<List<String>> getSampleRows() { return sampleRows; }
    public void setSampleRows(List<List<String>> sampleRows) { this.sampleRows = sampleRows; }
}
