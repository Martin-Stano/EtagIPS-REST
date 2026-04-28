package EtagIPSrest.models;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;


public class CTI {

    @SerializedName("year")
    @Expose
    private int year;

    @SerializedName("day")
    @Expose
    private int day;

    @SerializedName("transactionNumber")
    @Expose
    private int transactionNumber;


    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getDay() {
        return day;
    }

    public void setDay(int day) {
        this.day = day;
    }

    public int getTransactionNumber() {
        return transactionNumber;
    }

    public void setTransactionNumber(int transactionNumber) {
        this.transactionNumber = transactionNumber;
    }
}