package in.thinktek.aayaa.model.lists.api.stats;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class ApiStatsModel {
    @SerializedName("0")
    private final String userAccountType;

    @SerializedName("1")
    private final String apiName;
    @SerializedName("2")
    private final int apiUsedCountTotal;

    @SerializedName("3")
    private final int averageResponseSize;
    @SerializedName("4")
    private final int highestResponseSize;
    @SerializedName("5")
    private final int lowestResponseSize;

    @SerializedName("6")
    private final double averageResponseTime;
    @SerializedName("7")
    private final double highestResponseTime;
    @SerializedName("8")
    private final double lowestResponseTime;

    @SerializedName("9")
    private final int averageResponseSizeLast30Days;
    @SerializedName("a")
    private final int highestResponseSizeLast30Days;
    @SerializedName("b")
    private final int lowestResponseSizeLast30Days;

    @SerializedName("c")
    private final double averageResponseTimeLast30Days;
    @SerializedName("d")
    private final double highestResponseTimeLast30Days;
    @SerializedName("e")
    private final double lowestResponseTimeLast30Days;

    @SerializedName("f")
    private final int averageResponseSizeLast7Days;
    @SerializedName("g")
    private final int highestResponseSizeLast7Days;
    @SerializedName("h")
    private final int lowestResponseSizeLast7Days;

    @SerializedName("i")
    private final double averageResponseTimeLast7Days;
    @SerializedName("j")
    private final double highestResponseTimeLast7Days;
    @SerializedName("k")
    private final double lowestResponseTimeLast7Days;

    @SerializedName("l")
    private final int averageResponseSizeToday;
    @SerializedName("m")
    private final int highestResponseSizeToday;
    @SerializedName("n")
    private final int lowestResponseSizeToday;

    @SerializedName("o")
    private final double averageResponseTimeToday;
    @SerializedName("p")
    private final double highestResponseTimeToday;
    @SerializedName("q")
    private final double lowestResponseTimeToday;

    @SerializedName("r")
    private final int totalResponseSize;
    @SerializedName("s")
    private final double totalResponseTime;

    @SerializedName("t")
    private final int totalResponseSizeLast30Days;
    @SerializedName("u")
    private final double totalResponseTimeLast30Days;

    @SerializedName("v")
    private final int totalResponseSizeLast7Days;
    @SerializedName("w")
    private final double totalResponseTimeLast7Days;

    @SerializedName("x")
    private final int totalResponseSizeToday;
    @SerializedName("y")
    private final double totalResponseTimeToday;

    @SerializedName("z")
    private final int rank;

    @SerializedName("a1")
    private final int apiUsedCountLast30Days;
    @SerializedName("a2")
    private final int apiUsedCountLast7Days;
    @SerializedName("a3")
    private final int apiUsedCountToday;

    public ApiStatsModel(String userAccountType, String apiName, int apiUsedCountTotal,
                         int averageResponseSize, int highestResponseSize, int lowestResponseSize,
                         double averageResponseTime, double highestResponseTime, double lowestResponseTime,
                         int averageResponseSizeLast30Days, int highestResponseSizeLast30Days,
                         int lowestResponseSizeLast30Days, double averageResponseTimeLast30Days,
                         double highestResponseTimeLast30Days, double lowestResponseTimeLast30Days,
                         int averageResponseSizeLast7Days, int highestResponseSizeLast7Days, int lowestResponseSizeLast7Days,
                         double averageResponseTimeLast7Days, double highestResponseTimeLast7Days,
                         double lowestResponseTimeLast7Days, int averageResponseSizeToday, int highestResponseSizeToday,
                         int lowestResponseSizeToday, double averageResponseTimeToday, double highestResponseTimeToday,
                         double lowestResponseTimeToday, int totalResponseSize, double totalResponseTime,
                         int totalResponseSizeLast30Days, double totalResponseTimeLast30Days, int totalResponseSizeLast7Days,
                         double totalResponseTimeLast7Days, int totalResponseSizeToday, double totalResponseTimeToday,
                         int rank, int apiUsedCountLast30Days, int apiUsedCountLast7Days, int apiUsedCountToday) {
        this.userAccountType = userAccountType;
        this.apiName = apiName;
        this.apiUsedCountTotal = apiUsedCountTotal;
        this.averageResponseSize = averageResponseSize;
        this.highestResponseSize = highestResponseSize;
        this.lowestResponseSize = lowestResponseSize;
        this.averageResponseTime = averageResponseTime;
        this.highestResponseTime = highestResponseTime;
        this.lowestResponseTime = lowestResponseTime;
        this.averageResponseSizeLast30Days = averageResponseSizeLast30Days;
        this.highestResponseSizeLast30Days = highestResponseSizeLast30Days;
        this.lowestResponseSizeLast30Days = lowestResponseSizeLast30Days;
        this.averageResponseTimeLast30Days = averageResponseTimeLast30Days;
        this.highestResponseTimeLast30Days = highestResponseTimeLast30Days;
        this.lowestResponseTimeLast30Days = lowestResponseTimeLast30Days;
        this.averageResponseSizeLast7Days = averageResponseSizeLast7Days;
        this.highestResponseSizeLast7Days = highestResponseSizeLast7Days;
        this.lowestResponseSizeLast7Days = lowestResponseSizeLast7Days;
        this.averageResponseTimeLast7Days = averageResponseTimeLast7Days;
        this.highestResponseTimeLast7Days = highestResponseTimeLast7Days;
        this.lowestResponseTimeLast7Days = lowestResponseTimeLast7Days;
        this.averageResponseSizeToday = averageResponseSizeToday;
        this.highestResponseSizeToday = highestResponseSizeToday;
        this.lowestResponseSizeToday = lowestResponseSizeToday;
        this.averageResponseTimeToday = averageResponseTimeToday;
        this.highestResponseTimeToday = highestResponseTimeToday;
        this.lowestResponseTimeToday = lowestResponseTimeToday;
        this.totalResponseSize = totalResponseSize;
        this.totalResponseTime = totalResponseTime;
        this.totalResponseSizeLast30Days = totalResponseSizeLast30Days;
        this.totalResponseTimeLast30Days = totalResponseTimeLast30Days;
        this.totalResponseSizeLast7Days = totalResponseSizeLast7Days;
        this.totalResponseTimeLast7Days = totalResponseTimeLast7Days;
        this.totalResponseSizeToday = totalResponseSizeToday;
        this.totalResponseTimeToday = totalResponseTimeToday;
        this.rank = rank;
        this.apiUsedCountLast30Days = apiUsedCountLast30Days;
        this.apiUsedCountLast7Days = apiUsedCountLast7Days;
        this.apiUsedCountToday = apiUsedCountToday;
    }

    public String getUserAccountType() {
        return userAccountType;
    }

    public String getApiName() {
        return apiName;
    }

    public int getApiUsedCountTotal() {
        return apiUsedCountTotal;
    }

    public int getAverageResponseSize() {
        return averageResponseSize;
    }

    public int getHighestResponseSize() {
        return highestResponseSize;
    }

    public int getLowestResponseSize() {
        return lowestResponseSize;
    }

    public double getAverageResponseTime() {
        return averageResponseTime;
    }

    public double getHighestResponseTime() {
        return highestResponseTime;
    }

    public double getLowestResponseTime() {
        return lowestResponseTime;
    }

    public int getAverageResponseSizeLast30Days() {
        return averageResponseSizeLast30Days;
    }

    public int getHighestResponseSizeLast30Days() {
        return highestResponseSizeLast30Days;
    }

    public int getLowestResponseSizeLast30Days() {
        return lowestResponseSizeLast30Days;
    }

    public double getAverageResponseTimeLast30Days() {
        return averageResponseTimeLast30Days;
    }

    public double getHighestResponseTimeLast30Days() {
        return highestResponseTimeLast30Days;
    }

    public double getLowestResponseTimeLast30Days() {
        return lowestResponseTimeLast30Days;
    }

    public int getAverageResponseSizeLast7Days() {
        return averageResponseSizeLast7Days;
    }

    public int getHighestResponseSizeLast7Days() {
        return highestResponseSizeLast7Days;
    }

    public int getLowestResponseSizeLast7Days() {
        return lowestResponseSizeLast7Days;
    }

    public double getAverageResponseTimeLast7Days() {
        return averageResponseTimeLast7Days;
    }

    public double getHighestResponseTimeLast7Days() {
        return highestResponseTimeLast7Days;
    }

    public double getLowestResponseTimeLast7Days() {
        return lowestResponseTimeLast7Days;
    }

    public int getAverageResponseSizeToday() {
        return averageResponseSizeToday;
    }

    public int getHighestResponseSizeToday() {
        return highestResponseSizeToday;
    }

    public int getLowestResponseSizeToday() {
        return lowestResponseSizeToday;
    }

    public double getAverageResponseTimeToday() {
        return averageResponseTimeToday;
    }

    public double getHighestResponseTimeToday() {
        return highestResponseTimeToday;
    }

    public double getLowestResponseTimeToday() {
        return lowestResponseTimeToday;
    }

    public int getTotalResponseSize() {
        return totalResponseSize;
    }

    public double getTotalResponseTime() {
        return totalResponseTime;
    }

    public int getTotalResponseSizeLast30Days() {
        return totalResponseSizeLast30Days;
    }

    public double getTotalResponseTimeLast30Days() {
        return totalResponseTimeLast30Days;
    }

    public int getTotalResponseSizeLast7Days() {
        return totalResponseSizeLast7Days;
    }

    public double getTotalResponseTimeLast7Days() {
        return totalResponseTimeLast7Days;
    }

    public int getTotalResponseSizeToday() {
        return totalResponseSizeToday;
    }

    public double getTotalResponseTimeToday() {
        return totalResponseTimeToday;
    }

    public int getRank() {
        return rank;
    }

    public int getApiUsedCountLast30Days() {
        return apiUsedCountLast30Days;
    }

    public int getApiUsedCountLast7Days() {
        return apiUsedCountLast7Days;
    }

    public int getApiUsedCountToday() {
        return apiUsedCountToday;
    }
}
