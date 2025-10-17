package hu.nje.logbookapp.ui.aircraft;

import android.database.sqlite.SQLiteConstraintException;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import com.google.android.material.snackbar.Snackbar;

import hu.nje.logbookapp.R;
import hu.nje.logbookapp.data.LogbookDatabase;
import hu.nje.logbookapp.data.daos.AircraftDao;
import hu.nje.logbookapp.data.entities.Aircraft;
import hu.nje.logbookapp.databinding.FragmentAddAircraftBinding;

public class AddAircraftFragment extends Fragment {
    private AircraftDao dao;
    private FragmentAddAircraftBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAddAircraftBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);
        dao = LogbookDatabase.getDatabase(requireContext()).aircraftDao();

        // TYPE legördülő (airplane, sailplane, other)
        binding.etType.setSimpleItems(getResources().getStringArray(R.array.aircraft_type_options));
        binding.btnSave.setOnClickListener(b -> {
            String reg   = binding.etRegistration.getText() != null ? binding.etRegistration.getText().toString().trim() : "";
            String model = binding.etModel.getText() != null ? binding.etModel.getText().toString().trim() : "";
            String type  = binding.etType.getText() != null ? binding.etType.getText().toString().trim() : "";

            // @NonNull entitás mezők kötelező kitöltése a form-ban
            boolean hasError = false;
            if (TextUtils.isEmpty(reg))   { binding.etRegistration.setError(getString(R.string.required)); hasError = true; }
            if (TextUtils.isEmpty(model)) { binding.etModel.setError(getString(R.string.required)); hasError = true; }
            if (TextUtils.isEmpty(type))  { binding.etType.setError(getString(R.string.required)); hasError = true; }
            if (hasError) return;

            try {
                dao.insertSingle(new Aircraft(reg, model, type));
                NavHostFragment.findNavController(this).navigateUp();
            } catch (SQLiteConstraintException dup) {
                Snackbar.make(v, getString(R.string.aircraft_registration_conflict), Snackbar.LENGTH_LONG).show();
            } catch (IllegalStateException mainThreadErr) {
                Snackbar.make(v, getString(R.string.room_mainthread_blocked), Snackbar.LENGTH_LONG).show();
            } catch (Exception ex) {
                Snackbar.make(v, getString(R.string.unexpected_error), Snackbar.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}