package com.stubrown.energyusagelogger;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.StringTokenizer;

import static android.content.Context.MODE_PRIVATE;

public class FuelData
{
    private static final String TAG = "DEBUG:" + FuelData.class.getSimpleName();
    private static final int DATA_VERSION = 1;

    // file format (data version 1)
    // dataversion (int), datatype (string), datetime (long), reading (int), newyear (string)

    public enum EDataType
    {ELECTRIC, GAS} // do not alter order

    private final Context context;
    private final String strFileName;
    private final EDataType eDataType;
    private final ArrayList<Fuel> fuels = new ArrayList<>();

    public FuelData(Context context, String strFileName, EDataType type)
    {
        this.context = context;
        this.strFileName = strFileName;
        this.eDataType = type;
    }

    public void Add(Fuel fuel)
    {
        fuels.add(fuel);
    }

    public int Size()
    {
        return fuels.size();
    }

    public String getDateTime(int pos)
    {
        return fuels.get(pos).getDateTimeFormatted();
    }

    public String getNewYear(int pos)
    {
        return fuels.get(pos).getNewYear() ? context.getString(R.string.zeroed) : "";
    }

    public String getReading(int pos)
    {
        return fuels.get(pos).getReadingAsString();
    }

    public String getDelta(int pos)
    {
        return fuels.get(pos).getDeltaAsString();
    }

    public String getTotalDelta(int pos)
    {
        return context.getString(R.string.total_delta_colon, fuels.get(pos).getTotalDeltaAsString());
    }

    public void Delete(int pos)
    {
        fuels.remove(pos);
    }

    public boolean Save()
    {
        Log.d(TAG, "Save() start");
        boolean bResult = false;

        OutputStreamWriter outputStream = null;
        try
        {
            FileOutputStream file = context.openFileOutput(strFileName, MODE_PRIVATE);
            outputStream = new OutputStreamWriter(file);

            // write data lines
            for (Fuel fuel : fuels)
            {
                String strOutput = DATA_VERSION + ","
                        + eDataType + ","
                        + fuel.getDateTime() + ","
                        + fuel.getReadingAsInt() + ","
                        + fuel.getNewYear() + "\n";
                outputStream.write(strOutput);
                Log.d(TAG, "Save() Line = " + strOutput);
            }

            outputStream.close(); // also flushes
            bResult = true;
        }
        catch (IOException e)
        {
            Log.d(TAG, e.getMessage());
        }
        finally // in case exception
        {
            try
            {
                if(outputStream != null)
                {
                    outputStream.close(); // also flushes
                }
            }
            catch (IOException e)
            {
                Log.d(TAG, e.getMessage());
            }
        }

        if(bResult)
        {
            Toast.makeText(context, R.string.saved, Toast.LENGTH_SHORT).show();
        }
        else
        {
            Toast.makeText(context, R.string.unexpected_error, Toast.LENGTH_SHORT).show();
        }

        Log.d(TAG, "Save() end");
        return bResult;
    }

    public void Load()
    {
        Log.d(TAG, "Load() start");

        fuels.clear();

        File file = context.getFileStreamPath(strFileName);
        if (file.exists())
        {
            BufferedReader reader = null;
            try
            {
                reader = new BufferedReader(new InputStreamReader(context.openFileInput((strFileName))));

                // read data lines
                String strLineFromFile;
                while ((strLineFromFile = reader.readLine()) != null)
                {
                    Log.d(TAG, "Load() Line = " + strLineFromFile);
                    StringTokenizer tokens = new StringTokenizer(strLineFromFile, ",");
                    int iVersion = Integer.parseInt(tokens.nextToken());
                    if (iVersion == DATA_VERSION) // valid record?
                    {
                        EDataType eType = EDataType.valueOf(tokens.nextToken());
                        long lDateTime = Long.parseLong(tokens.nextToken());
                        int iReading = Integer.parseInt(tokens.nextToken());
                        boolean bNewYear = Boolean.parseBoolean(tokens.nextToken());

                        // create new fuel
                        switch (eType)
                        {
                            case ELECTRIC:
                            {
                                Fuel fuel = new ElectricFuel(lDateTime, iReading, bNewYear);
                                Add(fuel);
                                break;
                            }
                            case GAS:
                            {
                                Fuel fuel = new GasFuel(lDateTime, iReading, bNewYear);
                                Add(fuel);
                                break;
                            }
                            default:
                            {
                                Log.d(TAG, "Unknown loading type, ignoring record");
                            }
                        }
                    }
                }

                reader.close();
            }
            catch (IOException e)
            {
                Log.d(TAG, e.getMessage());
            }
            finally // in case exception
            {
                try
                {
                    if(reader != null)
                    {
                        reader.close(); // also flushes
                    }
                }
                catch (IOException e)
                {
                    Log.d(TAG, e.getMessage());
                }
            }
        }

        Log.d(TAG, "Load() end");
    }

    public void CalcDeltas()
    {
        int iLastReading = 0; // track deltas
        int iTotalDelta = 0;

        // calculate Delta and Total Delta
        for (Fuel fuel : fuels)
        {
            // calculate Delta and Total Delta
            // new year marked records always zero deltas
            if (fuel.getNewYear())
            {
                iLastReading = 0; // reset deltas
            }

            int iDelta;
            int iReading = fuel.getReadingAsInt();
            if (iLastReading == 0) // first record always 0 delta
            {
                iDelta = 0;
                iTotalDelta = 0;
            }
            else
            {
                iDelta = iReading - iLastReading;
                iTotalDelta += iDelta;
            }
            iLastReading = iReading;

            // update data
            fuel.setDeltas(iDelta, iTotalDelta);
        }
    }
}