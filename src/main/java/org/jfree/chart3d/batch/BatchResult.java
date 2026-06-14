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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The result of a batch chart generation job.  Contains the results for
 * all charts (both successful and failed), along with summary statistics.
 *
 * @since 2.2
 */
public class BatchResult {

    private final List<ChartResult> results;
    private final int successfulCount;
    private final int failedCount;
    private final long totalDurationMs;

    /**
     * Creates a new batch result.
     *
     * @param results  the individual chart results
     *     ({@code null} not permitted).
     * @param totalDurationMs  the total batch duration in milliseconds.
     */
    public BatchResult(List<ChartResult> results, long totalDurationMs) {
        if (results == null) {
            throw new IllegalArgumentException("Null 'results' argument.");
        }
        this.results = Collections.unmodifiableList(new ArrayList<>(results));
        int success = 0;
        int failed = 0;
        for (ChartResult r : this.results) {
            if (r.isSuccess()) {
                success++;
            } else {
                failed++;
            }
        }
        this.successfulCount = success;
        this.failedCount = failed;
        this.totalDurationMs = totalDurationMs;
    }

    /**
     * Returns an unmodifiable list of all chart results.
     *
     * @return The list of results (never {@code null}).
     */
    public List<ChartResult> getResults() {
        return this.results;
    }

    /**
     * Returns the number of successfully generated charts.
     *
     * @return The successful chart count.
     */
    public int getSuccessfulCount() {
        return this.successfulCount;
    }

    /**
     * Returns the number of charts that failed to generate.
     *
     * @return The failed chart count.
     */
    public int getFailedCount() {
        return this.failedCount;
    }

    /**
     * Returns the total number of charts in the batch.
     *
     * @return The total chart count.
     */
    public int getTotalCount() {
        return this.results.size();
    }

    /**
     * Returns the total batch duration in milliseconds.
     *
     * @return The total duration in milliseconds.
     */
    public long getTotalDurationMs() {
        return this.totalDurationMs;
    }

    /**
     * Returns {@code true} if all charts were generated successfully,
     * and {@code false} otherwise.
     *
     * @return {@code true} if all charts succeeded, {@code false} otherwise.
     */
    public boolean isAllSuccessful() {
        return this.failedCount == 0;
    }

    /**
     * Returns a list of results for charts that failed to generate.
     *
     * @return The list of failed results (never {@code null}).
     */
    public List<ChartResult> getFailedResults() {
        List<ChartResult> failed = new ArrayList<>();
        for (ChartResult r : this.results) {
            if (!r.isSuccess()) {
                failed.add(r);
            }
        }
        return Collections.unmodifiableList(failed);
    }

    /**
     * Returns a list of results for charts that were generated successfully.
     *
     * @return The list of successful results (never {@code null}).
     */
    public List<ChartResult> getSuccessfulResults() {
        List<ChartResult> successful = new ArrayList<>();
        for (ChartResult r : this.results) {
            if (r.isSuccess()) {
                successful.add(r);
            }
        }
        return Collections.unmodifiableList(successful);
    }

}
