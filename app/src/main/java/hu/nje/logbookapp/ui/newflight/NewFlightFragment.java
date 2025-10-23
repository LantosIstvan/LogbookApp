package hu.nje.logbookapp.ui.newflight;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import hu.nje.logbookapp.R;
import hu.nje.logbookapp.Utils;
import hu.nje.logbookapp.data.LogbookDatabase;
import hu.nje.logbookapp.data.entities.Aircraft;
import hu.nje.logbookapp.databinding.FragmentNewFlightBinding;

public class NewFlightFragment extends Fragment {
    private FragmentNewFlightBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentNewFlightBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        LogbookDatabase db = LogbookDatabase.getDatabase(requireContext());

        setupLaunchMethodDropdown();
        setupDateTimePickers();

        // Aircraft spinner feltöltése
        db.aircraftDao().getAll().observe(getViewLifecycleOwner(), list -> {
            List<String> regs = new ArrayList<>();
            for (Aircraft a : list) regs.add(a.getRegistration());
            ArrayAdapter<String> ad = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, regs);
            binding.spAircraft.setAdapter(ad);
        });

        // Időtartam frissítése
        TextWatcher tw = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { updateDuration(); }
            @Override public void afterTextChanged(Editable s) { updateDuration(); }
        };
        binding.etDeparture.addTextChangedListener(tw);
        binding.etArrival.addTextChangedListener(tw);

        binding.btnSave.setOnClickListener(v -> {
            try {
                String reg = binding.spAircraft.getSelectedItem() != null ? binding.spAircraft.getSelectedItem().toString() : "";
                String depApt = Utils.getText(binding.etDepartureAirport);
                String arrApt = Utils.getText(binding.etArrivalAirport);

                long depMillis = Utils.parseDateTimeToMillis(Utils.getText(binding.etDeparture));
                long arrMillis = Utils.parseDateTimeToMillis(Utils.getText(binding.etArrival));

                if (depMillis == 0L || arrMillis == 0L) throw new ParseException("Invalid or empty date/time fields", 0);
                if (reg.isEmpty() || depApt.isEmpty() || arrApt.isEmpty() || arrMillis <= depMillis) {
                    Toast.makeText(requireContext(), R.string.invalid_input, Toast.LENGTH_SHORT).show();
                    return;
                }

                hu.nje.logbookapp.data.entities.FlightLogs log = new hu.nje.logbookapp.data.entities.FlightLogs(
                        0,
                        reg,
                        Utils.getText(binding.etAto),
                        depMillis,
                        arrMillis,
                        depApt,
                        arrApt,
                        Utils.getText(binding.etLaunchMethod),
                        Utils.getText(binding.etTrainerPilotName)
                );

                db.flightLogsDao().insert(log);
                NavHostFragment.findNavController(this).navigateUp();
            } catch (ParseException e) {
                Toast.makeText(requireContext(), R.string.invalid_input, Toast.LENGTH_SHORT).show();
            } catch (Exception ex) {
                Toast.makeText(requireContext(), R.string.error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupLaunchMethodDropdown() {
        MaterialAutoCompleteTextView launchView = binding.etLaunchMethod;
        String[] items = getResources().getStringArray(R.array.launch_method_options);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_list_item_1,
                items
        );
        launchView.setAdapter(adapter);
        launchView.setKeyListener(null);
        launchView.setOnClickListener(v -> launchView.showDropDown());
    }

    private void setupDateTimePickers() {
        attachDateTimePicker(binding.etDeparture, "departurePicker");
        attachDateTimePicker(binding.etArrival, "arrivalPicker");
    }

    private void attachDateTimePicker(EditText target, String tagBase) {
        target.setOnClickListener(v -> {
            long existingMillis = Utils.parseDateTimeToMillis(Utils.getText(target));
            Calendar cal = Calendar.getInstance();
            if (existingMillis > 0) cal.setTimeInMillis(existingMillis);
            long initialDateSelection = (existingMillis > 0) ? existingMillis : System.currentTimeMillis();
            MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                    .setTitleText(R.string.select_date)
                    .setSelection(initialDateSelection)
                    .build();
            datePicker.addOnPositiveButtonClickListener(selectedDateMillisObj -> {
                long selectedDateMillis = (selectedDateMillisObj == null) ? 0L : selectedDateMillisObj;
                MaterialTimePicker timePicker = new MaterialTimePicker.Builder()
                        .setTimeFormat(TimeFormat.CLOCK_24H)
                        .setHour(cal.get(Calendar.HOUR_OF_DAY))
                        .setMinute(cal.get(Calendar.MINUTE))
                        .build();
                timePicker.addOnPositiveButtonClickListener(v1 -> {
                    int h = timePicker.getHour();
                    int m = timePicker.getMinute();
                    long finalMillis = Utils.combineDateAndTimeMillis(selectedDateMillis, h, m);
                    target.setText(Utils.fmt("%tF %tT", finalMillis, finalMillis).substring(0, 16));
                    updateDuration();
                });
                timePicker.show(getChildFragmentManager(), tagBase + "_time");
            });
            datePicker.show(getChildFragmentManager(), tagBase + "_date");
        });
    }

    private void updateDuration() {
        try {
            long dep = Utils.parseDateTimeToMillis(Utils.getText(binding.etDeparture));
            long arr = Utils.parseDateTimeToMillis(Utils.getText(binding.etArrival));
            long diff = Math.max(0, arr - dep);
            long mins = diff / 60000L;
            binding.tvDuration.setText(Utils.fmt("%d %s", mins, getString(R.string.minutes_short)));
        } catch (Exception ex) {
            Toast.makeText(requireContext(),
                    Utils.fmt("Exception error: %s", ex),
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}