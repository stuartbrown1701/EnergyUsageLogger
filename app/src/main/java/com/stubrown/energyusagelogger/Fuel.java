package com.stubrown.energyusagelogger;

import java.text.SimpleDateFormat;
import java.util.Date;

public abstract class Fuel
{
    private final String strDateTime;
    private final long lDateTime;
    private final String strReading;
    private final int iReading;
    private final boolean bNewYear;
    private String strDelta;
    private String strTotalDelta;

    public Fuel(long lDateTime, int iReading, boolean bNewYear)
    {
        if(lDateTime == 0) // no time set
        {
            this.lDateTime = System.currentTimeMillis();
        }
        else
        {
            this.lDateTime = lDateTime;
        }
        Date dNow = new Date(lDateTime);
        SimpleDateFormat dateFormat = new SimpleDateFormat ("dd.MM.yyyy HH:mm:ss");
        this.strDateTime = dateFormat.format(dNow);

        this.iReading = iReading;
        this.bNewYear = bNewYear;
        this.strReading = generateReadingString(this.iReading);
    }

    public String getDateTimeFormatted()
    {
        return this.strDateTime;
    }

    public long getDateTime()
    {
        return this.lDateTime;
    }

    public String getReadingAsString()
    {
        return this.strReading;
    }

    public int getReadingAsInt()
    {
        return this.iReading;
    }

    public boolean getNewYear()
    {
        return this.bNewYear;
    }

    public String getDeltaAsString()
    {
        return this.strDelta;
    }

    public String getTotalDeltaAsString()
    {
        return this.strTotalDelta;
    }

    public void setDeltas(int iDelta, int iTotalDelta)
    {
        this.strDelta = generateDeltaString(iDelta);
        this.strTotalDelta = generateTotalDeltaString(iTotalDelta);
    }

    public abstract String generateReadingString(int iReading);
    public abstract String generateDeltaString(int iDelta);
    public abstract String generateTotalDeltaString(int iTotalDelta);
}