package hu.nje.logbookapp.ui.aircraft;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import hu.nje.logbookapp.R;
import hu.nje.logbookapp.Utils;
import hu.nje.logbookapp.data.entities.Aircraft;
import hu.nje.logbookapp.databinding.ItemAircraftBinding;

public class AircraftAdapter extends ListAdapter<Aircraft, AircraftAdapter.AircraftViewHolder> {
    interface OnDeleteClick { void onDelete(Aircraft aircraft); }
    private final OnDeleteClick onDeleteClick;

    protected AircraftAdapter(OnDeleteClick onDeleteClick) {
        super(new DiffUtil.ItemCallback<Aircraft>() {
            @Override
            public boolean areItemsTheSame(@NonNull Aircraft oldItem, @NonNull Aircraft newItem) {
                // Aircraft entitás @NonNull miatt, getRegistration() sosem lehet NULL
                return oldItem.getRegistration().equals(newItem.getRegistration());
            }

            @Override
            public boolean areContentsTheSame(@NonNull Aircraft oldItem, @NonNull Aircraft newItem) {
                return TextUtils.equals(oldItem.getRegistration(), newItem.getRegistration())
                        && TextUtils.equals(oldItem.getModel(), newItem.getModel())
                        && TextUtils.equals(oldItem.getType(), newItem.getType());
            }
        });
        this.onDeleteClick = onDeleteClick;
    }

    @NonNull
    @Override
    public AircraftViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAircraftBinding binding = ItemAircraftBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new AircraftViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull AircraftViewHolder holder, int position) {
        Aircraft aircraft = getItem(position);
        holder.bind(aircraft, onDeleteClick);
    }

    static class AircraftViewHolder extends RecyclerView.ViewHolder {
        private final ItemAircraftBinding binding;

        AircraftViewHolder(@NonNull ItemAircraftBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Aircraft aircraft, OnDeleteClick onDeleteClick) {
            binding.aircraftRegistration.setText(aircraft.getRegistration());
            binding.aircraftModel.setText(aircraft.getModel());
            binding.aircraftType.setText(aircraft.getType());
            binding.deleteAircraftBtn.setContentDescription(Utils.fmt("%s %s",
                    binding.getRoot().getContext().getString(R.string.delete),
                    aircraft.getRegistration()
            ));
            binding.deleteAircraftBtn.setOnClickListener(v -> {
                if (getBindingAdapterPosition() != RecyclerView.NO_POSITION && onDeleteClick != null) {
                    onDeleteClick.onDelete(aircraft);
                }
            });
        }
    }
}