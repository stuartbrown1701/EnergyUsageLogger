package com.stubrown.energyusagelogger;

public class GasFuel extends Fuel
{
    public GasFuel(long lDateTime, int iReading, boolean bNewYear)
    {
        super(lDateTime, iReading, bNewYear);
    }

    @Override
    public String generateReadingString(int iReading)
    {
        return String.format("%05d", iReading);
    }

    @Override
    public String generateDeltaString(int iDelta)
    {
        return String.format("%+d", iDelta);
    }

    @Override
    public String generateTotalDeltaString(int iTotalDelta)
    {
        // convert m3 to kWh, used Google to search for
        float fKwh = iTotalDelta;
        fKwh = fKwh * 1.02264f;
        fKwh = fKwh * 39.3f;
        fKwh = fKwh / 3.6f;

        return String.format("%d (%d kWh)", iTotalDelta, Math.round(fKwh));
    }
}