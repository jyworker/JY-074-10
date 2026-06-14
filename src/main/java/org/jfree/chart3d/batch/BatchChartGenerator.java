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
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.jfree.chart3d.Chart3D;
import org.jfree.chart3d.Chart3DFactory;
import org.jfree.chart3d.data.JSONUtils;
import org.jfree.chart3d.data.KeyedValues;
import org.jfree.chart3d.data.PieDataset3D;
import org.jfree.chart3d.data.category.CategoryDataset3D;
import org.jfree.chart3d.data.category.StandardCategoryDataset3D;
import org.jfree.chart3d.data.xyz.XYZDataset;
import org.jfree.chart3d.export.ExportFormat;
import org.jfree.chart3d.export.ExportUtils;
import org.jfree.chart3d.graphics3d.RenderingInfo;
import org.jfree.chart3d.internal.Args;
import org.jfree.chart3d.style.ChartStyle;
import org.jfree.chart3d.style.ChartStyles;
import org.jfree.chart3d.util.json.JSONValue;
import org.jfree.chart3d.util.json.parser.ContainerFactory;
import org.jfree.chart3d.util.json.parser.JSONParser;
import org.jfree.chart3d.util.json.parser.ParseException;

/**
 * A batch chart generation engine that renders multiple charts in parallel
 * based on a JSON configuration file.
 * <br><br>
 * Key features:
 * <ul>
 *   <li>Reads chart definitions from a JSON configuration file</li>
 *   <li>Uses a thread pool for parallel rendering</li>
 *   <li>Exports charts as PNG, SVG, PDF, or JPEG via {@link ExportUtils}</li>
 *   <li>Supports progress callbacks via {@link ProgressListener}</li>
 *   <li>Error isolation - a single chart failure does not affect others</li>
 *   <li>Memory optimization - Graphics2D and image resources are released
 *       promptly after each chart is rendered</li>
 * </ul>
 *
 * @since 2.2
 */
public class BatchChartGenerator {

    private int threadPoolSize;
    private final List<ProgressListener> listeners;
    private long timeoutSeconds;

    /**
     * Creates a new batch chart generator with a default thread pool size
     * equal to the number of available processors.
     */
    public BatchChartGenerator() {
        this(Runtime.getRuntime().availableProcessors());
    }

    /**
     * Creates a new batch chart generator with the specified thread pool size.
     *
     * @param threadPoolSize  the thread pool size (must be positive).
     */
    public BatchChartGenerator(int threadPoolSize) {
        Args.positiveRequired(threadPoolSize, "threadPoolSize");
        this.threadPoolSize = threadPoolSize;
        this.listeners = Collections.synchronizedList(new ArrayList<>());
        this.timeoutSeconds = 0;
    }

    /**
     * Returns the thread pool size.
     *
     * @return The thread pool size.
     */
    public int getThreadPoolSize() {
        return this.threadPoolSize;
    }

    /**
     * Sets the thread pool size.
     *
     * @param size  the size (must be positive).
     */
    public void setThreadPoolSize(int size) {
        Args.positiveRequired(size, "size");
        this.threadPoolSize = size;
    }

    /**
     * Returns the timeout in seconds for the batch job.  A value of 0 means
     * no timeout.
     *
     * @return The timeout in seconds.
     */
    public long getTimeoutSeconds() {
        return this.timeoutSeconds;
    }

    /**
     * Sets the timeout in seconds for the batch job.  A value of 0 means
     * no timeout.
     *
     * @param seconds  the timeout in seconds (0 for no timeout).
     */
    public void setTimeoutSeconds(long seconds) {
        Args.negativeNotPermitted(seconds, "seconds");
        this.timeoutSeconds = seconds;
    }

    /**
     * Adds a progress listener.
     *
     * @param listener  the listener ({@code null} not permitted).
     */
    public void addProgressListener(ProgressListener listener) {
        Args.nullNotPermitted(listener, "listener");
        this.listeners.add(listener);
    }

    /**
     * Removes a progress listener.
     *
     * @param listener  the listener ({@code null} not permitted).
     */
    public void removeProgressListener(ProgressListener listener) {
        Args.nullNotPermitted(listener, "listener");
        this.listeners.remove(listener);
    }

    /**
     * Loads chart definitions from a JSON configuration file.
     *
     * @param configFile  the configuration file ({@code null} not permitted).
     *
     * @return The list of chart definitions (never {@code null}).
     *
     * @throws IOException if there is an I/O problem reading the file.
     * @throws ParseException if the JSON cannot be parsed.
     */
    @SuppressWarnings("unchecked")
    public List<ChartDefinition> loadDefinitions(File configFile)
            throws IOException, ParseException {
        Args.nullNotPermitted(configFile, "configFile");
        try (Reader reader = new FileReader(configFile)) {
            return loadDefinitions(reader, configFile.getParentFile());
        }
    }

    /**
     * Loads chart definitions from a JSON reader.
     *
     * @param reader  the reader ({@code null} not permitted).
     * @param baseDir  the base directory for resolving output paths
     *     ({@code null} permitted).
     *
     * @return The list of chart definitions (never {@code null}).
     *
     * @throws IOException if there is an I/O problem.
     * @throws ParseException if the JSON cannot be parsed.
     */
    @SuppressWarnings("unchecked")
    public List<ChartDefinition> loadDefinitions(Reader reader, File baseDir)
            throws IOException, ParseException {
        Args.nullNotPermitted(reader, "reader");
        JSONParser parser = new JSONParser();
        Map<String, Object> root = (Map<String, Object>) parser.parse(reader,
                createContainerFactory());

        List<ChartDefinition> definitions = new ArrayList<>();
        List<Map<String, Object>> charts =
                (List<Map<String, Object>>) root.get("charts");
        if (charts == null) {
            return definitions;
        }

        for (int i = 0; i < charts.size(); i++) {
            Map<String, Object> chartConfig = charts.get(i);
            ChartDefinition def = parseChartDefinition(chartConfig, baseDir, i);
            definitions.add(def);
        }

        return definitions;
    }

    @SuppressWarnings("unchecked")
    private ChartDefinition parseChartDefinition(Map<String, Object> config,
            File baseDir, int index) {
        String id = getString(config, "id", "chart-" + index);
        ChartDefinition def = new ChartDefinition(id);

        def.setChartType(getString(config, "type", "bar"));
        def.setTitle(getString(config, "title", ""));
        def.setSubtitle(getString(config, "subtitle", null));
        def.setWidth(getInt(config, "width", 800));
        def.setHeight(getInt(config, "height", 600));
        def.setStyle(getString(config, "style", "default"));

        String formatStr = getString(config, "format", "PNG").toUpperCase();
        try {
            def.setOutputFormat(ExportFormat.valueOf(formatStr));
        } catch (IllegalArgumentException e) {
            def.setOutputFormat(ExportFormat.PNG);
        }

        String outputPath = getString(config, "output", null);
        if (outputPath != null) {
            File outputFile = new File(outputPath);
            if (!outputFile.isAbsolute() && baseDir != null) {
                outputFile = new File(baseDir, outputPath);
            }
            def.setOutputFile(outputFile);
        }

        def.setRowAxisLabel(getString(config, "rowAxisLabel", null));
        def.setColumnAxisLabel(getString(config, "columnAxisLabel", null));
        def.setValueAxisLabel(getString(config, "valueAxisLabel", null));
        def.setXAxisLabel(getString(config, "xAxisLabel", null));
        def.setYAxisLabel(getString(config, "yAxisLabel", null));
        def.setZAxisLabel(getString(config, "zAxisLabel", null));

        Object datasetObj = config.get("dataset");
        if (datasetObj instanceof Map) {
            def.setDatasetConfig((Map<String, Object>) datasetObj);
        }

        return def;
    }

    private String getString(Map<String, Object> map, String key,
            String defaultValue) {
        Object value = map.get(key);
        if (value instanceof String) {
            return (String) value;
        }
        return defaultValue;
    }

    private int getInt(Map<String, Object> map, String key, int defaultValue) {
        Object value = map.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value instanceof String) {
            try {
                return Integer.parseInt((String) value);
            } catch (NumberFormatException e) {
                // fall through
            }
        }
        return defaultValue;
    }

    /**
     * Generates all charts defined in the specified configuration file.
     *
     * @param configFile  the configuration file ({@code null} not permitted).
     *
     * @return The batch result (never {@code null}).
     *
     * @throws IOException if there is an I/O problem reading the config.
     * @throws ParseException if the JSON configuration cannot be parsed.
     * @throws InterruptedException if the batch job is interrupted.
     */
    public BatchResult generate(File configFile)
            throws IOException, ParseException, InterruptedException {
        Args.nullNotPermitted(configFile, "configFile");
        List<ChartDefinition> definitions = loadDefinitions(configFile);
        return generate(definitions);
    }

    /**
     * Generates all charts from the specified list of definitions.
     *
     * @param definitions  the chart definitions ({@code null} not permitted).
     *
     * @return The batch result (never {@code null}).
     *
     * @throws InterruptedException if the batch job is interrupted.
     */
    public BatchResult generate(List<ChartDefinition> definitions)
            throws InterruptedException {
        Args.nullNotPermitted(definitions, "definitions");

        int totalCharts = definitions.size();
        fireBatchStarted(totalCharts);

        long startTime = System.currentTimeMillis();
        ChartResult[] results = new ChartResult[totalCharts];
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);
        CountDownLatch latch = new CountDownLatch(totalCharts);

        ExecutorService executor = Executors.newFixedThreadPool(
                this.threadPoolSize);

        try {
            for (int i = 0; i < totalCharts; i++) {
                final int index = i;
                final ChartDefinition def = definitions.get(i);
                executor.submit(() -> {
                    ChartResult result = null;
                    try {
                        result = generateSingleChart(def, index);
                        successCount.incrementAndGet();
                    } catch (Exception ex) {
                        long duration = System.currentTimeMillis() - startTime;
                        result = ChartResult.failure(def.getChartId(), index,
                                ex, duration);
                        failCount.incrementAndGet();
                    } finally {
                        results[index] = result;
                        fireChartCompleted(result.getChartIndex(),
                                result.getChartId(), result.isSuccess(),
                                result.getError());
                        latch.countDown();
                    }
                });
            }

            if (this.timeoutSeconds > 0) {
                latch.await(this.timeoutSeconds, TimeUnit.SECONDS);
            } else {
                latch.await();
            }
        } finally {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }

        long totalDuration = System.currentTimeMillis() - startTime;
        List<ChartResult> resultList = new ArrayList<>();
        for (ChartResult r : results) {
            if (r != null) {
                resultList.add(r);
            }
        }

        BatchResult batchResult = new BatchResult(resultList, totalDuration);
        fireBatchCompleted(successCount.get(), failCount.get());
        return batchResult;
    }

    /**
     * Generates a single chart.
     *
     * @param def  the chart definition ({@code null} not permitted).
     * @param index  the index of the chart in the batch.
     *
     * @return The chart result (never {@code null}).
     *
     * @throws Exception if chart generation fails.
     */
    private ChartResult generateSingleChart(ChartDefinition def, int index)
            throws Exception {
        long startTime = System.currentTimeMillis();
        Chart3D chart = null;
        RenderingInfo info = null;

        try {
            chart = buildChart(def);

            File outputFile = def.getOutputFile();
            if (outputFile == null) {
                throw new IllegalStateException(
                        "No output file specified for chart: " + def.getChartId());
            }

            File parentDir = outputFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }

            int w = def.getWidth();
            int h = def.getHeight();
            ExportFormat format = def.getOutputFormat();

            switch (format) {
                case PNG:
                    info = ExportUtils.writeAsPNG(chart, w, h, outputFile);
                    break;
                case JPEG:
                    info = ExportUtils.writeAsJPEG(chart, w, h, outputFile);
                    break;
                case SVG:
                    info = ExportUtils.writeAsSVG(chart, w, h, outputFile);
                    break;
                case PDF:
                    info = ExportUtils.writeAsPDF(chart, w, h, outputFile);
                    break;
                default:
                    throw new IllegalStateException(
                            "Unsupported export format: " + format);
            }

            long duration = System.currentTimeMillis() - startTime;
            return ChartResult.success(def.getChartId(), index, outputFile,
                    info, duration);

        } finally {
            if (chart != null) {
                chart = null;
            }
            System.gc();
        }
    }

    /**
     * Builds a {@link Chart3D} instance from the specified definition.
     *
     * @param def  the chart definition ({@code null} not permitted).
     *
     * @return The chart (never {@code null}).
     */
    @SuppressWarnings("unchecked")
    public Chart3D buildChart(ChartDefinition def) {
        Args.nullNotPermitted(def, "def");

        ChartStyle style = resolveStyle(def.getStyle());
        Chart3DFactory.setDefaultChartStyle(style);

        String type = def.getChartType().toLowerCase();
        String title = def.getTitle();
        String subtitle = def.getSubtitle();

        Chart3D chart;
        switch (type) {
            case "pie":
                PieDataset3D<String> pieData = buildPieDataset(def);
                chart = Chart3DFactory.createPieChart(title, subtitle, pieData);
                break;

            case "bar":
                CategoryDataset3D barData = buildCategoryDataset(def);
                chart = Chart3DFactory.createBarChart(title, subtitle, barData,
                        def.getRowAxisLabel(), def.getColumnAxisLabel(),
                        def.getValueAxisLabel());
                break;

            case "stackedbar":
            case "stacked_bar":
                CategoryDataset3D stackedData = buildCategoryDataset(def);
                chart = Chart3DFactory.createStackedBarChart(title, subtitle,
                        stackedData, def.getRowAxisLabel(),
                        def.getColumnAxisLabel(), def.getValueAxisLabel());
                break;

            case "line":
                CategoryDataset3D lineData = buildCategoryDataset(def);
                chart = Chart3DFactory.createLineChart(title, subtitle, lineData,
                        def.getRowAxisLabel(), def.getColumnAxisLabel(),
                        def.getValueAxisLabel());
                break;

            case "area":
                CategoryDataset3D areaData = buildCategoryDataset(def);
                chart = Chart3DFactory.createAreaChart(title, subtitle, areaData,
                        def.getRowAxisLabel(), def.getColumnAxisLabel(),
                        def.getValueAxisLabel());
                break;

            case "scatter":
                XYZDataset<String> scatterData = buildXYZDataset(def);
                chart = Chart3DFactory.createScatterChart(title, subtitle,
                        scatterData, def.getXAxisLabel(), def.getYAxisLabel(),
                        def.getZAxisLabel());
                break;

            case "xyzbar":
            case "xyz_bar":
                XYZDataset<String> xyzBarData = buildXYZDataset(def);
                chart = Chart3DFactory.createXYZBarChart(title, subtitle,
                        xyzBarData, def.getXAxisLabel(), def.getYAxisLabel(),
                        def.getZAxisLabel());
                break;

            case "xyzline":
            case "xyz_line":
                XYZDataset<String> xyzLineData = buildXYZDataset(def);
                chart = Chart3DFactory.createXYZLineChart(title, subtitle,
                        xyzLineData, def.getXAxisLabel(), def.getYAxisLabel(),
                        def.getZAxisLabel());
                break;

            default:
                throw new IllegalArgumentException(
                        "Unsupported chart type: " + type);
        }

        return chart;
    }

    @SuppressWarnings("unchecked")
    private PieDataset3D<String> buildPieDataset(ChartDefinition def) {
        Map<String, Object> config = def.getDatasetConfig();
        if (config == null) {
            throw new IllegalArgumentException(
                    "No dataset configuration for chart: " + def.getChartId());
        }
        Object data = config.get("data");
        if (data == null) {
            throw new IllegalArgumentException(
                    "No dataset data for chart: " + def.getChartId());
        }
        String jsonStr = JSONValue.toJSONString(data);
        KeyedValues<String, Number> kv = JSONUtils.readKeyedValues(jsonStr);
        if (kv instanceof PieDataset3D) {
            return (PieDataset3D<String>) kv;
        }
        throw new IllegalStateException(
                "Unexpected dataset type for pie chart: " + def.getChartId());
    }

    @SuppressWarnings("unchecked")
    private CategoryDataset3D buildCategoryDataset(ChartDefinition def) {
        Map<String, Object> config = def.getDatasetConfig();
        if (config == null) {
            throw new IllegalArgumentException(
                    "No dataset configuration for chart: " + def.getChartId());
        }
        String jsonStr = JSONValue.toJSONString(config);
        return (StandardCategoryDataset3D) JSONUtils.readKeyedValues3D(jsonStr);
    }

    @SuppressWarnings("unchecked")
    private XYZDataset<String> buildXYZDataset(ChartDefinition def) {
        Map<String, Object> config = def.getDatasetConfig();
        if (config == null) {
            throw new IllegalArgumentException(
                    "No dataset configuration for chart: " + def.getChartId());
        }
        Object data = config.get("data");
        if (data == null) {
            throw new IllegalArgumentException(
                    "No dataset data for chart: " + def.getChartId());
        }
        String jsonStr = JSONValue.toJSONString(data);
        return JSONUtils.readXYZDataset(jsonStr);
    }

    private ChartStyle resolveStyle(String styleName) {
        if (styleName == null) {
            return Chart3DFactory.getDefaultChartStyle();
        }
        switch (styleName.toLowerCase()) {
            case "default":
            case "orson1":
                return ChartStyles.createOrson1Style();
            case "orson2":
                return ChartStyles.createOrson2Style();
            case "pastel":
                return ChartStyles.createPastelStyle();
            case "icecube":
            case "ice_cube":
                return ChartStyles.createIceCubeStyle();
            case "logicalfont":
            case "logical_font":
                return ChartStyles.createLogicalFontStyle();
            default:
                return Chart3DFactory.getDefaultChartStyle();
        }
    }

    private void fireBatchStarted(int totalCharts) {
        List<ProgressListener> snapshot;
        synchronized (this.listeners) {
            snapshot = new ArrayList<>(this.listeners);
        }
        for (ProgressListener l : snapshot) {
            try {
                l.batchStarted(totalCharts);
            } catch (Exception e) {
                // listener exceptions are isolated
            }
        }
    }

    private void fireChartCompleted(int chartIndex, String chartId,
            boolean success, Exception error) {
        List<ProgressListener> snapshot;
        synchronized (this.listeners) {
            snapshot = new ArrayList<>(this.listeners);
        }
        for (ProgressListener l : snapshot) {
            try {
                l.chartCompleted(chartIndex, chartId, success, error);
            } catch (Exception e) {
                // listener exceptions are isolated
            }
        }
    }

    private void fireBatchCompleted(int successfulCount, int failedCount) {
        List<ProgressListener> snapshot;
        synchronized (this.listeners) {
            snapshot = new ArrayList<>(this.listeners);
        }
        for (ProgressListener l : snapshot) {
            try {
                l.batchCompleted(successfulCount, failedCount);
            } catch (Exception e) {
                // listener exceptions are isolated
            }
        }
    }

    private static ContainerFactory createContainerFactory() {
        return new ContainerFactory() {
            @Override
            public Map createObjectContainer() {
                return new java.util.LinkedHashMap();
            }

            @Override
            public List creatArrayContainer() {
                return new java.util.ArrayList();
            }
        };
    }

}
