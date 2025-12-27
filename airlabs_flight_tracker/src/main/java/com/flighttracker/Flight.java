package com.flighttracker;

import com.google.gson.annotations.SerializedName;

public class Flight {
    @SerializedName("airline_iata")
    public String airlineIata;

    @SerializedName("dep_iata")
    public String depIata;

    @SerializedName("arr_iata")
    public String arrIata;

    @SerializedName("flight_number")
    public String flightNumber;

    @SerializedName("arr_time")
    public String arrTime;

    @SerializedName("arr_estimated")
    public String arrEstimated;

    @SerializedName("delayed")
    public Integer delayed;

    @SerializedName("arr_terminal")
    public String arrTerminal;

    @SerializedName("status")
    public String status;

    @Override
    public String toString() {
        return String.format("%s, %s > %s, %s, %s, %s, %s, %s, %s",
                airlineIata, depIata, arrIata, flightNumber, arrTime, arrEstimated, delayed, arrTerminal, status);
    }
}
