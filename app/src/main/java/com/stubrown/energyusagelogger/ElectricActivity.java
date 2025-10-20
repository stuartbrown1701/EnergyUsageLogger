package com.stubrown.energyusagelogger;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.widget.Toast;

public class ElectricActivity extends AppCompatActivity implements FuelAdapter.ItemClicked
{
    private FuelData electricFuelData;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_electric);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

        ActionBar actionBar = getSupportActionBar();
        if(actionBar != null)
        {
            actionBar.setTitle(R.string.electric_history);
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        RecyclerView recyclerView = findViewById(R.id.rvElectricList);
        recyclerView.setHasFixedSize(true);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, true);
        recyclerView.setLayoutManager(layoutManager);

        electricFuelData = new FuelData(this, getString(R.string.electric_filename), FuelData.EDataType.ELECTRIC);
        electricFuelData.Load();
        electricFuelData.CalcDeltas();

        FuelAdapter fuelAdapter = new FuelAdapter(this, electricFuelData);
        recyclerView.setAdapter(fuelAdapter);
        recyclerView.scrollToPosition(electricFuelData.Size() - 1); // scroll to top
    }

    @Override
    public void onItemClicked(int index)
    {
        Toast.makeText(this, getString(R.string.item_clicked, electricFuelData.getReading(index)), Toast.LENGTH_SHORT).show();
    }
}