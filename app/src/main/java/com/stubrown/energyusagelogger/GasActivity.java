package com.stubrown.energyusagelogger;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.widget.Toast;

public class GasActivity extends AppCompatActivity implements FuelAdapter.ItemClicked
{
    private FuelData gasFuelData;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_gas);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

        ActionBar actionBar = getSupportActionBar();
        if(actionBar != null)
        {
            actionBar.setTitle(R.string.gas_history);
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        RecyclerView recyclerView = findViewById(R.id.rvGasList);
        recyclerView.setHasFixedSize(true);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, true);
        recyclerView.setLayoutManager(layoutManager);

        gasFuelData = new FuelData(this, getString(R.string.gas_filename), FuelData.EDataType.GAS);
        gasFuelData.Load();
        gasFuelData.CalcDeltas();

        FuelAdapter fuelAdapter = new FuelAdapter(this, gasFuelData);
        recyclerView.setAdapter(fuelAdapter);
        recyclerView.scrollToPosition(gasFuelData.Size() - 1); // scroll to top
    }

    @Override
    public void onItemClicked(int index)
    {
        Toast.makeText(this, getString(R.string.item_clicked, gasFuelData.getReading(index)), Toast.LENGTH_SHORT).show();
    }
}