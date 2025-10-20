package com.stubrown.energyusagelogger;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity
{
    private EditText etElectricReading;
    private TextView tvElectricPreviousReading;
    private CheckBox cbElectricNewYear;
    private EditText etGasReading;
    private TextView tvGasPreviousReading;
    private CheckBox cbGasNewYear;

    private FuelData electricFuelData;
    private FuelData gasFuelData;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

        ActionBar actionBar = getSupportActionBar();
        if(actionBar != null)
        {
            actionBar.setTitle(R.string.app_name);
            actionBar.setIcon(R.drawable.ic_action_name);
            actionBar.setDisplayUseLogoEnabled(true);
            actionBar.setDisplayShowHomeEnabled(true);
        }

        etElectricReading = findViewById(R.id.etElectricReading);
        tvElectricPreviousReading = findViewById(R.id.tvElectricPreviousReading);
        cbElectricNewYear = findViewById(R.id.cbElectricNewYear);
        Button butSaveElectricReading = findViewById(R.id.butSaveElectricReading);
        etGasReading = findViewById(R.id.etGasReading);
        tvGasPreviousReading = findViewById(R.id.tvGasPreviousReading);
        cbGasNewYear = findViewById(R.id.cbGasNewYear);
        Button butSaveGasReading = findViewById(R.id.butSaveGasReading);

        electricFuelData = new FuelData(MainActivity.this, getString(R.string.electric_filename), FuelData.EDataType.ELECTRIC);
        gasFuelData = new FuelData(MainActivity.this, getString(R.string.gas_filename), FuelData.EDataType.GAS);

        butSaveElectricReading.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                SharedOnClick(FuelData.EDataType.ELECTRIC);
            }
        });

        butSaveGasReading.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                SharedOnClick(FuelData.EDataType.GAS);
            }
        });
    }

    @Override
    protected void onStart()
    {
        super.onStart();

        electricFuelData.Load(); // must load here as data not reloaded when back from other activities
        gasFuelData.Load(); // must load here as data not reloaded when back from other activities

        UpdateScreenDetails(electricFuelData, tvElectricPreviousReading, cbElectricNewYear);
        UpdateScreenDetails(gasFuelData, tvGasPreviousReading, cbGasNewYear);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu)
    {
        getMenuInflater().inflate(R.menu.main, menu);

        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item)
    {
        switch(item.getItemId())
        {
            case R.id.menu_electric:
            {
                startActivity(new Intent(MainActivity.this, ElectricActivity.class));
                break;
            }
            case R.id.menu_gas:
            {
                startActivity(new Intent(MainActivity.this, GasActivity.class));
                break;
            }
            case R.id.menu_about:
            {
                startActivity(new Intent(MainActivity.this, AboutActivity.class));
                break;
            }
            default :
            {
                Toast.makeText(MainActivity.this, R.string.unexpected_error, Toast.LENGTH_SHORT).show();
            }
        }

        return super.onOptionsItemSelected(item);
    }

    private void UpdateScreenDetails(FuelData fuelData, TextView tvPreviousReading, CheckBox cbNewYear)
    {
        // get last reading
        int iSize = fuelData.Size();
        if(iSize > 0)
        {
            tvPreviousReading.setText(getString(R.string.previous_reading, fuelData.getReading(iSize - 1)));
            tvPreviousReading.setVisibility(View.VISIBLE);
            cbNewYear.setChecked(false); // if previous then don't auto check zeroed
        }
        else
        {
            tvPreviousReading.setVisibility(View.GONE);
            cbNewYear.setChecked(true); // if not previous then auto check zeroed
        }
    }

    private void SharedOnClick(FuelData.EDataType eDataType)
    {
        EditText etReading;
        CheckBox cbNewYear;
        TextView tvPreviousReading;
        int resId;
        FuelData fuelData;

        switch(eDataType)
        {
            case ELECTRIC :
            {
                etReading = etElectricReading;
                cbNewYear = cbElectricNewYear;
                tvPreviousReading = tvElectricPreviousReading;
                resId = R.string.electric;
                fuelData = electricFuelData;
                break;
            }
            case GAS :
            {
                etReading = etGasReading;
                cbNewYear = cbGasNewYear;
                tvPreviousReading = tvGasPreviousReading;
                resId = R.string.gas;
                fuelData = gasFuelData;
                break;
            }
            default :
            {
                Toast.makeText(MainActivity.this, R.string.unexpected_error, Toast.LENGTH_SHORT).show();
                return;
            }
        }

        String strReading = etReading.getText().toString().trim();
        if(strReading.isEmpty())
        {
            Toast.makeText(MainActivity.this, getString(R.string.input_missing, getString(resId)), Toast.LENGTH_SHORT).show();
        }
        else // save
        {
            if(SaveReading(eDataType, fuelData, Integer.parseInt(strReading), cbNewYear.isChecked()))
            {
                etReading.setText("");
            }
        }

        // update whatever result
        UpdateScreenDetails(fuelData, tvPreviousReading, cbNewYear);
    }

    private boolean SaveReading(FuelData.EDataType eDataType, FuelData fuelData, int iReading, boolean bNewYear)
    {
        Fuel fuel;

        switch(eDataType)
        {
            case ELECTRIC :
            {
                fuel = new ElectricFuel(0, iReading, bNewYear);
                break;
            }
            case GAS :
            {
                fuel = new GasFuel(0, iReading, bNewYear);
                fuelData = gasFuelData;
                break;
            }
            default :
            {
                Toast.makeText(MainActivity.this, R.string.unexpected_error, Toast.LENGTH_SHORT).show();
                return false;
            }
        }

        fuelData.Add(fuel);
        return fuelData.Save();
    }
}