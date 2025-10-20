package com.stubrown.energyusagelogger;

import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

public class FuelAdapter extends RecyclerView.Adapter<FuelAdapter.ViewHolder>
{
    private final FuelData fuelData;
    private final Context context; // activity
    private final ItemClicked item; // recycler view item clicked

    public interface ItemClicked
    {
        void onItemClicked(int index);
    }

    public FuelAdapter(Context context, FuelData fuelData)
    {
        this.fuelData = fuelData;
        this.context = context;
        this.item = (ItemClicked) context;
    }

    public class ViewHolder extends RecyclerView.ViewHolder
    {
        private final TextView tvId;
        private final TextView tvDate;
        private final TextView tvNewYear;
        private final ImageView ivDelete;
        private final TextView tvReading;
        private final TextView tvDelta;
        private final TextView tvTotalDelta;

        public ViewHolder(@NonNull View itemView)
        {
            super(itemView);

            tvId = itemView.findViewById(R.id.tvId);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvNewYear = itemView.findViewById(R.id.tvNewYear);
            ivDelete = itemView.findViewById(R.id.ivDelete);
            tvReading = itemView.findViewById(R.id.tvReading);
            tvDelta = itemView.findViewById(R.id.tvDelta);
            tvTotalDelta = itemView.findViewById(R.id.tvTotalDelta);

            // row item clicked
            itemView.setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View v)
                {
                    item.onItemClicked((int)v.getTag());
                }
            });

            // row delete clicked
            ivDelete.setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View v)
                {
                    showDialog((int)v.getTag());
                }
            });
        }
    }

    public void showDialog(final int pos)
    {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(R.string.confirmation);
        builder.setIcon(R.drawable.ic_action_name);
        builder.setMessage(context.getString(R.string.are_you_sure, fuelData.getReading(pos)));
        builder.setPositiveButton(R.string.yes, new DialogInterface.OnClickListener()
        {
            @Override
            public void onClick(DialogInterface dialog, int which)
            {
                // Delete row fuelData
                fuelData.Delete(pos);
                fuelData.Save();
                fuelData.CalcDeltas();
                notifyDataSetChanged();
                dialog.dismiss();
            }
        });

        builder.setNegativeButton(R.string.no, new DialogInterface.OnClickListener()
        {
            @Override
            public void onClick(DialogInterface dialog, int which)
            {
                dialog.dismiss();
            }
        });

        builder.show();
    }

    @NonNull
    @Override
    public FuelAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType)
    {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_fuel, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull FuelAdapter.ViewHolder holder, int position)
    {
        holder.itemView.setTag(position); // save fuel id for each row click
        holder.ivDelete.setTag(position); // save fuel id for delete button click

        holder.tvId.setText(Integer.toString(position+1)); // display id starts at 1
        holder.tvDate.setText(fuelData.getDateTime(position));
        holder.tvNewYear.setText(fuelData.getNewYear(position));
        holder.tvReading.setText(fuelData.getReading(position));
        holder.tvDelta.setText(fuelData.getDelta(position));
        holder.tvTotalDelta.setText(fuelData.getTotalDelta(position));
    }

    @Override
    public int getItemCount()
    {
        return fuelData.Size();
    }
}
