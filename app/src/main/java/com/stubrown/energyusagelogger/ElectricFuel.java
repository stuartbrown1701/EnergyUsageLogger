package com.stubrown.energyusagelogger;

public class ElectricFuel extends Fuel
{
    public ElectricFuel(long lDateTime, int iReading, boolean bNewYear)
    {
        super(lDateTime, iReading, bNewYear);
    }

    @Override
    public String generateReadingString(int iReading)
    {
        return String.format("%07d", iReading);
    }

    @Override
    public String generateDeltaString(int iDelta)
    {
        return String.format("%+d", iDelta);
    }

    @Override
    public String generateTotalDeltaString(int iTotalDelta)
    {
        return String.format("%d", iTotalDelta);
    }
}