package hu.nje.logbookapp.ui.profile;

import java.util.Calendar;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.snackbar.Snackbar;

import hu.nje.logbookapp.R;
import hu.nje.logbookapp.Utils;
import hu.nje.logbookapp.data.LogbookDatabase;
import hu.nje.logbookapp.data.daos.ProfileDao;
import hu.nje.logbookapp.data.entities.Profile;
import hu.nje.logbookapp.databinding.FragmentProfileBinding;

public class ProfileFragment extends Fragment {
    private FragmentProfileBinding binding;
    private ProfileDao profileDao;

    @Nullable
    private Profile currentProfile = null;
    @Nullable
    private String imageUri = null;

    private final ActivityResultLauncher<String[]> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri == null) return;
                imageUri = uri.toString();
                requireContext()
                        .getContentResolver()
                        .takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                loadAvatarWithGlide(uri);
            });

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        LogbookDatabase db = LogbookDatabase.getDatabase(requireContext());
        profileDao = db.profileDao();
        profileDao.ensureProfileExists();
        LiveData<Profile> live = profileDao.getSingle();

        binding.btnChangePhoto.setOnClickListener(v -> pickImageLauncher.launch(new String[]{"image/*"}));
        binding.etBirthDate.setOnClickListener(v -> showBirthDatePicker());
        binding.etBirthDate.setOnFocusChangeListener((v1, hasFocus) -> {
            if (hasFocus) showBirthDatePicker();
        });
        live.observe(getViewLifecycleOwner(), profile -> {
            currentProfile = profile;
            if (profile == null) return;
            binding.etFirstName.setText(profile.getFirstName());
            binding.etLastName.setText(profile.getLastName());
            binding.etAddress.setText(profile.getAddress());
            binding.etPhone.setText(profile.getPhoneNumber());
            binding.etEmail.setText(profile.getEmail());
            binding.etBirthDate.setText(Utils.formatDate(profile.getBirthDate(), requireContext()));
            imageUri = profile.getProfilePictureUri();
            if (!TextUtils.isEmpty(imageUri)) {
                loadAvatarWithGlide(Uri.parse(imageUri));
            } else {
                loadAvatarWithGlide(null);
            }
        });
        binding.btnSave.setOnClickListener(v -> {
            if (currentProfile == null) return;
            try {
                long birthMillis = currentProfile.getBirthDate();
                String firstName = Utils.getText(binding.etFirstName);
                String lastName  = Utils.getText(binding.etLastName);
                String address   = Utils.getText(binding.etAddress);
                String phone     = Utils.getText(binding.etPhone);
                String email     = Utils.getText(binding.etEmail);

                Profile p = new Profile(
                        currentProfile.getId(),
                        firstName,
                        lastName,
                        birthMillis,
                        address,
                        phone,
                        email,
                        imageUri
                );

                profileDao.upsertProfile(p);
                Snackbar.make(v, getString(R.string.saved), Snackbar.LENGTH_SHORT).show();
            } catch (Exception ex) {
                Snackbar.make(v, getString(R.string.unexpected_error), Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void loadAvatarWithGlide(@Nullable Uri uri) {
        RequestOptions opts = RequestOptions
                .bitmapTransform(new com.bumptech.glide.load.resource.bitmap.CircleCrop())
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher);
        if (uri == null) {
            Glide.with(this).load(R.mipmap.ic_launcher).apply(opts).into(binding.ivProfile);
        } else {
            Glide.with(this).load(uri).apply(opts).into(binding.ivProfile);
        }
    }

    private void showBirthDatePicker() {
        if (currentProfile == null) return; // Nem nyitjuk meg a pickert, ha nincs adat

        CalendarConstraints.Builder constraints = new CalendarConstraints.Builder()
                .setEnd(Calendar.getInstance().getTimeInMillis());

        long existingBirthDate = currentProfile.getBirthDate();
        long preselect = (existingBirthDate > 0) ? existingBirthDate : MaterialDatePicker.todayInUtcMilliseconds();

        MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder
                .datePicker()
                .setTitleText(getString(R.string.select_date))
                .setSelection(preselect)
                .setCalendarConstraints(constraints.build())
                .build();

        datePicker.addOnPositiveButtonClickListener(selection -> {
            if (selection == null) return;
            binding.etBirthDate.setText(Utils.formatDate(selection, requireContext()));
            if (currentProfile != null) {
                currentProfile.setBirthDate(selection);
            }
        });

        datePicker.show(getParentFragmentManager(), "birthdate_picker");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}