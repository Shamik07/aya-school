package in.thinktek.aayaa.viewholder.api.performance;


import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ApiPerformanceAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int rootLayout;

    private String apiParentName;
    private String apiName;

    private int averageResponseSize;
    private int averageResponseSizeLast30Days;
    private int averageResponseSizeLast7Days;
    private int averageResponseSizeToday;

    private int highestResponseSize;
    private int highestResponseSizeLast30Days;
    private int highestResponseSizeLast7Days;
    private int highestResponseSizeToday;

    private int lowestResponseSize;
    private int lowestResponseSizeLast30Days;
    private int lowestResponseSizeLast7Days;
    private int lowestResponseSizeToday;

    private int totalResponseSize;
    private int totalResponseSizeLast30Days;
    private int totalResponseSizeLast7Days;
    private int totalResponseSizeToday;

    private double averageResponseTime;
    private double averageResponseTimeLast30Days;
    private double averageResponseTimeLast7Days;
    private double averageResponseTimeToday;

    private double highestResponseTime;
    private double highestResponseTimeLast30Days;
    private double highestResponseTimeLast7Days;
    private double highestResponseTimeToday;

    private double lowestResponseTime;
    private double lowestResponseTimeLast30Days;
    private double lowestResponseTimeLast7Days;
    private double lowestResponseTimeToday;

    private double totalResponseTime;
    private double totalResponseTimeLast30Days;
    private double totalResponseTimeLast7Days;
    private double totalResponseTimeToday;

    private int apiUsedCountTotal;
    private int apiUsedCountLast30Days;
    private int apiUsedCountLast7Days;
    private int apiUsedCountToday;


    ApiPerformanceAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ApiPerformanceAbstractModelItem) {
            ApiPerformanceAbstractModelItem inItem = (ApiPerformanceAbstractModelItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    String getApiParentName() {
        return apiParentName;
    }

    public void setApiParentName(String apiParentName) {
        this.apiParentName = apiParentName;
    }

    public int getAverageResponseSize() {
        return averageResponseSize;
    }

    public void setAverageResponseSize(int averageResponseSize) {
        this.averageResponseSize = averageResponseSize;
    }

    public int getHighestResponseSize() {
        return highestResponseSize;
    }

    public void setHighestResponseSize(int highestResponseSize) {
        this.highestResponseSize = highestResponseSize;
    }

    public int getLowestResponseSize() {
        return lowestResponseSize;
    }

    public void setLowestResponseSize(int lowestResponseSize) {
        this.lowestResponseSize = lowestResponseSize;
    }

    public double getAverageResponseTime() {
        return averageResponseTime;
    }

    public void setAverageResponseTime(double averageResponseTime) {
        this.averageResponseTime = averageResponseTime;
    }

    public double getHighestResponseTime() {
        return highestResponseTime;
    }

    public void setHighestResponseTime(double highestResponseTime) {
        this.highestResponseTime = highestResponseTime;
    }

    public double getLowestResponseTime() {
        return lowestResponseTime;
    }

    public void setLowestResponseTime(double lowestResponseTime) {
        this.lowestResponseTime = lowestResponseTime;
    }

    public int getAverageResponseSizeLast30Days() {
        return averageResponseSizeLast30Days;
    }

    public void setAverageResponseSizeLast30Days(int averageResponseSizeLast30Days) {
        this.averageResponseSizeLast30Days = averageResponseSizeLast30Days;
    }

    public int getHighestResponseSizeLast30Days() {
        return highestResponseSizeLast30Days;
    }

    public void setHighestResponseSizeLast30Days(int highestResponseSizeLast30Days) {
        this.highestResponseSizeLast30Days = highestResponseSizeLast30Days;
    }

    public int getLowestResponseSizeLast30Days() {
        return lowestResponseSizeLast30Days;
    }

    public void setLowestResponseSizeLast30Days(int lowestResponseSizeLast30Days) {
        this.lowestResponseSizeLast30Days = lowestResponseSizeLast30Days;
    }

    public double getAverageResponseTimeLast30Days() {
        return averageResponseTimeLast30Days;
    }

    public void setAverageResponseTimeLast30Days(double averageResponseTimeLast30Days) {
        this.averageResponseTimeLast30Days = averageResponseTimeLast30Days;
    }

    public double getHighestResponseTimeLast30Days() {
        return highestResponseTimeLast30Days;
    }

    public void setHighestResponseTimeLast30Days(double highestResponseTimeLast30Days) {
        this.highestResponseTimeLast30Days = highestResponseTimeLast30Days;
    }

    public double getLowestResponseTimeLast30Days() {
        return lowestResponseTimeLast30Days;
    }

    public void setLowestResponseTimeLast30Days(double lowestResponseTimeLast30Days) {
        this.lowestResponseTimeLast30Days = lowestResponseTimeLast30Days;
    }

    public int getAverageResponseSizeLast7Days() {
        return averageResponseSizeLast7Days;
    }

    public void setAverageResponseSizeLast7Days(int averageResponseSizeLast7Days) {
        this.averageResponseSizeLast7Days = averageResponseSizeLast7Days;
    }

    public int getHighestResponseSizeLast7Days() {
        return highestResponseSizeLast7Days;
    }

    public void setHighestResponseSizeLast7Days(int highestResponseSizeLast7Days) {
        this.highestResponseSizeLast7Days = highestResponseSizeLast7Days;
    }

    public int getLowestResponseSizeLast7Days() {
        return lowestResponseSizeLast7Days;
    }

    public void setLowestResponseSizeLast7Days(int lowestResponseSizeLast7Days) {
        this.lowestResponseSizeLast7Days = lowestResponseSizeLast7Days;
    }

    public double getAverageResponseTimeLast7Days() {
        return averageResponseTimeLast7Days;
    }

    public void setAverageResponseTimeLast7Days(double averageResponseTimeLast7Days) {
        this.averageResponseTimeLast7Days = averageResponseTimeLast7Days;
    }

    public double getHighestResponseTimeLast7Days() {
        return highestResponseTimeLast7Days;
    }

    public void setHighestResponseTimeLast7Days(double highestResponseTimeLast7Days) {
        this.highestResponseTimeLast7Days = highestResponseTimeLast7Days;
    }

    public double getLowestResponseTimeLast7Days() {
        return lowestResponseTimeLast7Days;
    }

    public void setLowestResponseTimeLast7Days(double lowestResponseTimeLast7Days) {
        this.lowestResponseTimeLast7Days = lowestResponseTimeLast7Days;
    }

    public int getAverageResponseSizeToday() {
        return averageResponseSizeToday;
    }

    public void setAverageResponseSizeToday(int averageResponseSizeToday) {
        this.averageResponseSizeToday = averageResponseSizeToday;
    }

    public int getHighestResponseSizeToday() {
        return highestResponseSizeToday;
    }

    public void setHighestResponseSizeToday(int highestResponseSizeToday) {
        this.highestResponseSizeToday = highestResponseSizeToday;
    }

    public int getLowestResponseSizeToday() {
        return lowestResponseSizeToday;
    }

    public void setLowestResponseSizeToday(int lowestResponseSizeToday) {
        this.lowestResponseSizeToday = lowestResponseSizeToday;
    }

    public double getAverageResponseTimeToday() {
        return averageResponseTimeToday;
    }

    public void setAverageResponseTimeToday(double averageResponseTimeToday) {
        this.averageResponseTimeToday = averageResponseTimeToday;
    }

    public double getHighestResponseTimeToday() {
        return highestResponseTimeToday;
    }

    public void setHighestResponseTimeToday(double highestResponseTimeToday) {
        this.highestResponseTimeToday = highestResponseTimeToday;
    }

    public double getLowestResponseTimeToday() {
        return lowestResponseTimeToday;
    }

    public void setLowestResponseTimeToday(double lowestResponseTimeToday) {
        this.lowestResponseTimeToday = lowestResponseTimeToday;
    }

    public int getTotalResponseSize() {
        return totalResponseSize;
    }

    public void setTotalResponseSize(int totalResponseSize) {
        this.totalResponseSize = totalResponseSize;
    }

    public double getTotalResponseTime() {
        return totalResponseTime;
    }

    public void setTotalResponseTime(double totalResponseTime) {
        this.totalResponseTime = totalResponseTime;
    }

    public int getTotalResponseSizeLast30Days() {
        return totalResponseSizeLast30Days;
    }

    public void setTotalResponseSizeLast30Days(int totalResponseSizeLast30Days) {
        this.totalResponseSizeLast30Days = totalResponseSizeLast30Days;
    }

    public double getTotalResponseTimeLast30Days() {
        return totalResponseTimeLast30Days;
    }

    public void setTotalResponseTimeLast30Days(double totalResponseTimeLast30Days) {
        this.totalResponseTimeLast30Days = totalResponseTimeLast30Days;
    }

    public int getTotalResponseSizeLast7Days() {
        return totalResponseSizeLast7Days;
    }

    public void setTotalResponseSizeLast7Days(int totalResponseSizeLast7Days) {
        this.totalResponseSizeLast7Days = totalResponseSizeLast7Days;
    }

    public double getTotalResponseTimeLast7Days() {
        return totalResponseTimeLast7Days;
    }

    public void setTotalResponseTimeLast7Days(double totalResponseTimeLast7Days) {
        this.totalResponseTimeLast7Days = totalResponseTimeLast7Days;
    }

    public int getTotalResponseSizeToday() {
        return totalResponseSizeToday;
    }

    public void setTotalResponseSizeToday(int totalResponseSizeToday) {
        this.totalResponseSizeToday = totalResponseSizeToday;
    }

    public double getTotalResponseTimeToday() {
        return totalResponseTimeToday;
    }

    public void setTotalResponseTimeToday(double totalResponseTimeToday) {
        this.totalResponseTimeToday = totalResponseTimeToday;
    }

    public int getApiUsedCountTotal() {
        return apiUsedCountTotal;
    }

    public void setApiUsedCountTotal(int apiUsedCountTotal) {
        this.apiUsedCountTotal = apiUsedCountTotal;
    }

    public int getApiUsedCountLast30Days() {
        return apiUsedCountLast30Days;
    }

    public void setApiUsedCountLast30Days(int apiUsedCountLast30Days) {
        this.apiUsedCountLast30Days = apiUsedCountLast30Days;
    }

    public int getApiUsedCountLast7Days() {
        return apiUsedCountLast7Days;
    }

    public void setApiUsedCountLast7Days(int apiUsedCountLast7Days) {
        this.apiUsedCountLast7Days = apiUsedCountLast7Days;
    }

    public int getApiUsedCountToday() {
        return apiUsedCountToday;
    }

    public void setApiUsedCountToday(int apiUsedCountToday) {
        this.apiUsedCountToday = apiUsedCountToday;
    }

    public String getApiName() {
        return apiName;
    }

    public void setApiName(String apiName) {
        this.apiName = apiName;
    }
}