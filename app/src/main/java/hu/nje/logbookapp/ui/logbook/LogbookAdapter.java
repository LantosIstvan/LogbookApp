package hu.nje.logbookapp.ui.logbook;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import hu.nje.logbookapp.R;
import hu.nje.logbookapp.Utils;
import hu.nje.logbookapp.data.entities.FlightLogs;
import hu.nje.logbookapp.databinding.ItemLogbookBinding;

public class LogbookAdapter extends ListAdapter<FlightLogs, LogbookAdapter.LogbookViewHolder> {
    interface OnDeleteClick { void onDelete(FlightLogs flightLogs); }
    private final OnDeleteClick onDeleteClick;

    public LogbookAdapter(OnDeleteClick onDeleteClick) {
        super(new DiffUtil.ItemCallback<FlightLogs>() {
            @Override
            public boolean areItemsTheSame(@NonNull FlightLogs oldItem, @NonNull FlightLogs newItem) {
                // FlightLogs entitás @PrimaryKey(autoGenerate = true) miatt, getId() sosem lehet NULL
                return oldItem.getId() == newItem.getId();
            }

            @Override
            public boolean areContentsTheSame(@NonNull FlightLogs oldItem, @NonNull FlightLogs newItem) {
                return oldItem.getDepartureDate() == newItem.getDepartureDate()
                        && oldItem.getArrivalDate() == newItem.getArrivalDate()
                        && oldItem.getDepartureAirport().equals(newItem.getDepartureAirport())
                        && oldItem.getArrivalAirport().equals(newItem.getArrivalAirport())
                        && oldItem.getAircraftRegistration().equals(newItem.getAircraftRegistration());
            }
        });
        this.onDeleteClick = onDeleteClick;
    }

    @NonNull
    @Override
    public LogbookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemLogbookBinding binding = ItemLogbookBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new LogbookViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull LogbookViewHolder holder, int position) {
        FlightLogs flightlogs = getItem(position);
        holder.bind(flightlogs, onDeleteClick);
    }

    static class LogbookViewHolder extends RecyclerView.ViewHolder {
        private final ItemLogbookBinding binding;

        LogbookViewHolder(@NonNull ItemLogbookBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(FlightLogs flightlogs, OnDeleteClick onDeleteClick) {
            Context context = binding.getRoot().getContext();
            long dep = flightlogs.getDepartureDate();
            long arr = flightlogs.getArrivalDate();

            binding.tvTitle.setText(Utils.fmt("%s • %s", Utils.formatDate(dep, context), flightlogs.getAircraftRegistration()));
            binding.tvSubtitle.setText(Utils.fmt("%s → %s", flightlogs.getDepartureAirport(), flightlogs.getArrivalAirport()));
            binding.tvDuration.setText(Utils.fmt(
                    "%d %s",
                    (Math.max(0, (arr - dep) / 60000)),
                    context.getString(R.string.minutes_short)
            ));
            binding.tvDepArr.setText(context.getString(R.string.dep_arr_fmt,
                    Utils.formatDateTime(dep, context),
                    Utils.formatDateTime(arr, context))
            );
            binding.tvAto.setText(context.getString(R.string.ato_fmt, flightlogs.getAto()));
            binding.tvLaunchMethod.setText(context.getString(R.string.launch_method_fmt, flightlogs.getLaunchMethod()));
            binding.tvTrainer.setText(context.getString(R.string.trainer_fmt, flightlogs.getTrainerPilotName()));
            binding.deleteLogbookBtn.setContentDescription(context.getString(R.string.delete));
            binding.deleteLogbookBtn.setOnClickListener(v -> {
                if (getBindingAdapterPosition() != RecyclerView.NO_POSITION && onDeleteClick != null) {
                    onDeleteClick.onDelete(flightlogs);
                }
            });
        }
    }
}