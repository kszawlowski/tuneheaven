package com.wolfrasoft.tuneheaven.config;

import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
@Component
public class AppProperties {

    private String songExportPath;
    private String reportExportPath;
    private List<String> lowVolumeWarningRecipents;
    private List<String> lowYouthVolumeWarningRecipents;

    public List<String> getLowVolumeWarningRecipents() {
        return lowVolumeWarningRecipents;
    }

    public void setLowVolumeWarningRecipents(List<String> lowVolumeWarningRecipents) {
        this.lowVolumeWarningRecipents = lowVolumeWarningRecipents;
    }

    public List<String> getLowYouthVolumeWarningRecipents() {
        return lowYouthVolumeWarningRecipents;
    }

    public void setLowYouthVolumeWarningRecipents(List<String> lowYouthVolumeWarningRecipents) {
        this.lowYouthVolumeWarningRecipents = lowYouthVolumeWarningRecipents;
    }

    public String getSongExportPath() {
        return songExportPath;
    }

    public String getReportExportPath() {
        return reportExportPath;
    }

    public void setSongExportPath(String songExportPath) {
        this.songExportPath = songExportPath;
    }

    public void setReportExportPath(String reportExportPath) {
        this.reportExportPath = reportExportPath;
    }
}
