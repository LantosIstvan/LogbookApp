package hu.nje.logbookapp.ui.aircraft;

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
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import hu.nje.logbookapp.R;
import hu.nje.logbookapp.data.LogbookDatabase;
import hu.nje.logbookapp.data.daos.AircraftDao;
import hu.nje.logbookapp.data.entities.Aircraft;
import hu.nje.logbookapp.databinding.FragmentAircraftBinding;

public class AircraftFragment extends Fragment {
    private FragmentAircraftBinding binding;
    private AircraftDao dao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAircraftBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dao = LogbookDatabase.getDatabase(requireContext()).aircraftDao();

        AircraftAdapter adapter = new AircraftAdapter(aircraft -> {
            try {
                // Synchronous delete. If Room is configured to allow main thread queries
                dao.deleteSingle(aircraft);
            } catch (SQLiteConstraintException ex) {
                Snackbar.make(view, getString(R.string.aircraft_delete_blocked_has_flights),
                        Snackbar.LENGTH_LONG).show();
            } catch (Exception ex) {
                Snackbar.make(view, getString(R.string.unexpected_error), Snackbar.LENGTH_LONG).show();
            }
        });

        binding.aircraftsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.aircraftsRecyclerView.addItemDecoration(
                new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
        binding.aircraftsRecyclerView.setAdapter(adapter);

        LiveData<List<Aircraft>> all = dao.getAll();
        all.observe(getViewLifecycleOwner(), adapter::submitList);

        FloatingActionButton fab = binding.addAircraftFab;
        fab.setOnClickListener(btn -> {
            NavController nav = NavHostFragment.findNavController(this);
            nav.navigate(R.id.action_navigation_aircrafts_to_addAircraftFragment);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}