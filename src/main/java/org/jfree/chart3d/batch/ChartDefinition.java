/* ===========================================================
 * Orson Charts : a 3D chart library for the Java(tm) platform
 * ===========================================================
 * 
 * (C)opyright 2013-present, by David Gilbert.  All rights reserved.
 * 
 * https://github.com/jfree/orson-charts
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 * 
 * [Oracle and Java are registered trademarks of Oracle and/or its affiliates. 
 * Other names may be trademarks of their respective owners.]
 * 
 * If you do not wish to be bound by the terms of the GPL, an alternative
 * license is available to sponsors (higher tiers only) of the JFree projects.
 * For details, please see visit:
 *
 * https://github.com/sponsors/jfree
 * 
 */

package org.jfree.chart3d.batch;

import java.io.File;
import java.util.Map;
import org.jfree.chart3d.export.ExportFormat;
import org.jfree.chart3d.internal.Args;

/**
 * Defines the configuration for a single chart in a batch generation job.
 * Instances of this class are typically created by parsing a JSON configuration
 * file using {@link BatchChartGenerator#loadDefinitions(java.io.File)}.
 *
 * @since 2.2
 */
public class ChartDefinition {

    private final String chartId;
    private String chartType;
    private String title;
    private String subtitle;
    private int width;
    private int height;
    private ExportFormat outputFormat;
    private File outputFile;
    private String style;
    private Map<String, Object> datasetConfig;
    private String rowAxisLabel;
    private String columnAxisLabel;
    private String valueAxisLabel;
    private String xAxisLabel;
    private String yAxisLabel;
    private String zAxisLabel;

    /**
     * Creates a new chart definition with the specified identifier.
     *
     * @param chartId  the chart identifier ({@code null} not permitted).
     */
    public ChartDefinition(String chartId) {
        Args.nullNotPermitted(chartId, "chartId");
        this.chartId = chartId;
        this.chartType = "bar";
        this.title = "";
        this.subtitle = "";
        this.width = 800;
        this.height = 600;
        this.outputFormat = ExportFormat.PNG;
        this.style = "default";
    }

    /**
     * Returns the chart identifier.
     *
     * @return The chart identifier (never {@code null}).
     */
    public String getChartId() {
        return this.chartId;
    }

    /**
     * Returns the chart type.
     *
     * @return The chart type (never {@code null}).
     */
    public String getChartType() {
        return this.chartType;
    }

    /**
     * Sets the chart type.  Supported types include: {@code "bar"},
     * {@code "stackedBar"}, {@code "line"}, {@code "area"}, {@code "pie"},
     * {@code "scatter"}, {@code "xyzBar"}, {@code "xyzLine"},
     * {@code "surface"}.
     *
     * @param chartType  the chart type ({@code null} not permitted).
     */
    public void setChartType(String chartType) {
        Args.nullNotPermitted(chartType, "chartType");
        this.chartType = chartType;
    }

    /**
     * Returns the chart title.
     *
     * @return The chart title (possibly {@code null}).
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * Sets the chart title.
     *
     * @param title  the title ({@code null} permitted).
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Returns the chart subtitle.
     *
     * @return The chart subtitle (possibly {@code null}).
     */
    public String getSubtitle() {
        return this.subtitle;
    }

    /**
     * Sets the chart subtitle.
     *
     * @param subtitle  the subtitle ({@code null} permitted).
     */
    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    /**
     * Returns the chart width in pixels.
     *
     * @return The chart width.
     */
    public int getWidth() {
        return this.width;
    }

    /**
     * Sets the chart width in pixels.
     *
     * @param width  the width (must be positive).
     */
    public void setWidth(int width) {
        Args.positiveRequired(width, "width");
        this.width = width;
    }

    /**
     * Returns the chart height in pixels.
     *
     * @return The chart height.
     */
    public int getHeight() {
        return this.height;
    }

    /**
     * Sets the chart height in pixels.
     *
     * @param height  the height (must be positive).
     */
    public void setHeight(int height) {
        Args.positiveRequired(height, "height");
        this.height = height;
    }

    /**
     * Returns the output format.
     *
     * @return The output format (never {@code null}).
     */
    public ExportFormat getOutputFormat() {
        return this.outputFormat;
    }

    /**
     * Sets the output format.
     *
     * @param outputFormat  the output format ({@code null} not permitted).
     */
    public void setOutputFormat(ExportFormat outputFormat) {
        Args.nullNotPermitted(outputFormat, "outputFormat");
        this.outputFormat = outputFormat;
    }

    /**
     * Returns the output file.
     *
     * @return The output file (possibly {@code null}).
     */
    public File getOutputFile() {
        return this.outputFile;
    }

    /**
     * Sets the output file.
     *
     * @param outputFile  the output file ({@code null} permitted).
     */
    public void setOutputFile(File outputFile) {
        this.outputFile = outputFile;
    }

    /**
     * Returns the style name.
     *
     * @return The style name (never {@code null}).
     */
    public String getStyle() {
        return this.style;
    }

    /**
     * Sets the style name.  Recognized style names include:
     * {@code "default"}, {@code "orson1"}, {@code "orson2"},
     * {@code "pastel"}, {@code "iceCube"}, {@code "logicalFont"}.
     *
     * @param style  the style name ({@code null} not permitted).
     */
    public void setStyle(String style) {
        Args.nullNotPermitted(style, "style");
        this.style = style;
    }

    /**
     * Returns the dataset configuration map.
     *
     * @return The dataset configuration (possibly {@code null}).
     */
    public Map<String, Object> getDatasetConfig() {
        return this.datasetConfig;
    }

    /**
     * Sets the dataset configuration map.
     *
     * @param datasetConfig  the dataset configuration ({@code null} permitted).
     */
    public void setDatasetConfig(Map<String, Object> datasetConfig) {
        this.datasetConfig = datasetConfig;
    }

    /**
     * Returns the row axis label.
     *
     * @return The row axis label (possibly {@code null}).
     */
    public String getRowAxisLabel() {
        return this.rowAxisLabel;
    }

    /**
     * Sets the row axis label.
     *
     * @param label  the label ({@code null} permitted).
     */
    public void setRowAxisLabel(String label) {
        this.rowAxisLabel = label;
    }

    /**
     * Returns the column axis label.
     *
     * @return The column axis label (possibly {@code null}).
     */
    public String getColumnAxisLabel() {
        return this.columnAxisLabel;
    }

    /**
     * Sets the column axis label.
     *
     * @param label  the label ({@code null} permitted).
     */
    public void setColumnAxisLabel(String label) {
        this.columnAxisLabel = label;
    }

    /**
     * Returns the value axis label.
     *
     * @return The value axis label (possibly {@code null}).
     */
    public String getValueAxisLabel() {
        return this.valueAxisLabel;
    }

    /**
     * Sets the value axis label.
     *
     * @param label  the label ({@code null} permitted).
     */
    public void setValueAxisLabel(String label) {
        this.valueAxisLabel = label;
    }

    /**
     * Returns the X-axis label (for XYZ charts).
     *
     * @return The X-axis label (possibly {@code null}).
     */
    public String getXAxisLabel() {
        return this.xAxisLabel;
    }

    /**
     * Sets the X-axis label (for XYZ charts).
     *
     * @param label  the label ({@code null} permitted).
     */
    public void setXAxisLabel(String label) {
        this.xAxisLabel = label;
    }

    /**
     * Returns the Y-axis label (for XYZ charts).
     *
     * @return The Y-axis label (possibly {@code null}).
     */
    public String getYAxisLabel() {
        return this.yAxisLabel;
    }

    /**
     * Sets the Y-axis label (for XYZ charts).
     *
     * @param label  the label ({@code null} permitted).
     */
    public void setYAxisLabel(String label) {
        this.yAxisLabel = label;
    }

    /**
     * Returns the Z-axis label (for XYZ charts).
     *
     * @return The Z-axis label (possibly {@code null}).
     */
    public String getZAxisLabel() {
        return this.zAxisLabel;
    }

    /**
     * Sets the Z-axis label (for XYZ charts).
     *
     * @param label  the label ({@code null} permitted).
     */
    public void setZAxisLabel(String label) {
        this.zAxisLabel = label;
    }

}
