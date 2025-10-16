package hu.nje.logbookapp.ui.logbook;

import java.util.List;

import android.database.sqlite.SQLiteConstraintException;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.android.material.snackbar.Snackbar;

import hu.nje.logbookapp.R;
import hu.nje.logbookapp.Utils;
import hu.nje.logbookapp.data.LogbookDatabase;
import hu.nje.logbookapp.data.entities.FlightLogs;
import hu.nje.logbookapp.databinding.FragmentLogbookBinding;

public class LogbookFragment extends Fragment {
    private FragmentLogbookBinding binding;
    private enum SortOrder { LATEST, OLDEST }
    private final MutableLiveData<SortOrder> sortOrderLiveData = new MutableLiveData<>(SortOrder.LATEST);

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLogbookBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        LogbookDatabase db = LogbookDatabase.getDatabase(requireContext());

        binding.logbookRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.logbookRecyclerView.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));

        LogbookAdapter adapter = new LogbookAdapter(log -> {
            try {
                db.flightLogsDao().deleteSingle(log);
            } catch (SQLiteConstraintException ex) {
                Snackbar.make(view, getString(R.string.cannot_delete_in_use), Snackbar.LENGTH_LONG).show();
                return;
            } catch (Exception ex) {
                Snackbar.make(view, getString(R.string.unexpected_error), Snackbar.LENGTH_LONG).show();
                return;
            }
            Snackbar.make(view, getString(R.string.deleted), Snackbar.LENGTH_SHORT).show();
        });
        binding.logbookRecyclerView.setAdapter(adapter);

        // ChipGroup eseménykezelője
        binding.sortChipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chipLatest) {
                sortOrderLiveData.setValue(SortOrder.LATEST);
            } else if (checkedId == R.id.chipOldest) {
                sortOrderLiveData.setValue(SortOrder.OLDEST);
            }
        });

        // Rendezési logika
        LiveData<List<FlightLogs>> sortedLogs = Transformations.switchMap(sortOrderLiveData, order -> {
            if (order == SortOrder.OLDEST) {
                return db.flightLogsDao().oldest();
            } else {
                return db.flightLogsDao().latest(); // Alapértelmezett a LATEST
            }
        });

        // A RecyclerView adaptere a transzformált LiveData-t figyeli.
        sortedLogs.observe(getViewLifecycleOwner(), newList -> {
            adapter.submitList(newList, () -> {
                if (binding != null) binding.logbookRecyclerView.scrollToPosition(0);
            });
        });

        // Összesített idő
        db.flightLogsDao().totalMinutes().observe(getViewLifecycleOwner(), minutes -> {
            if (minutes == null) minutes = 0L;
            binding.tvTotalTime.setText(Utils.fmt("%d %s %d %s",
                    (minutes / 60), getString(R.string.hours_short),
                    (minutes % 60), getString(R.string.minutes_short)
            ));
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}