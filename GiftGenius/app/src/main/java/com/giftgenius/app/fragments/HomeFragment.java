package com.giftgenius.app.fragments;

import android.app.Application;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.giftgenius.app.R;
import com.giftgenius.app.adapters.GiftAdapter;
import com.giftgenius.app.databinding.FragmentHomeBinding;
import com.giftgenius.app.models.Gift;
import com.giftgenius.app.repository.GiftRepository;
import com.giftgenius.app.viewmodels.GiftViewModel;
import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private GiftAdapter giftAdapter;
    private GiftViewModel viewModel;
    private List<Gift> giftList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupViewModel();
        setupAdapter();
        setupListeners();
    }

    private void setupViewModel() {
        Application app = (Application) requireContext().getApplicationContext();
        GiftRepository repository = GiftRepository.getInstance(app);
        viewModel = new GiftViewModel(app, repository);
        viewModel.getGifts().observe(getViewLifecycleOwner(), gifts -> {
            if (gifts != null && !gifts.isEmpty()) {
                giftList.clear();
                giftList.addAll(gifts);
                giftAdapter.notifyDataSetChanged();
                binding.rvResults.setVisibility(View.VISIBLE);
                binding.tvEmpty.setVisibility(View.GONE);
                binding.tvError.setVisibility(View.GONE);
            } else {
                binding.rvResults.setVisibility(View.GONE);
                binding.tvEmpty.setVisibility(View.VISIBLE);
            }
        });
        viewModel.getLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.btnGenerate.setEnabled(!isLoading);
        });
        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                binding.tvError.setText(error);
                binding.tvError.setVisibility(View.VISIBLE);
                Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
            } else {
                binding.tvError.setVisibility(View.GONE);
            }
        });
        viewModel.getOfflineMode().observe(getViewLifecycleOwner(), isOffline -> {
            binding.tvOffline.setVisibility(isOffline ? View.VISIBLE : View.GONE);
        });
    }

    private void setupAdapter() {
        giftAdapter = new GiftAdapter(giftList, gift -> {
            viewModel.toggleFavorite(gift);
            Toast.makeText(getContext(),
                    gift.isFavorite() ? R.string.removed_from_favorites : R.string.added_to_favorites,
                    Toast.LENGTH_SHORT).show();
        });

        binding.rvResults.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvResults.setAdapter(giftAdapter);
    }

    private void setupListeners() {
        binding.btnGenerate.setOnClickListener(v -> {
            String recipient = binding.etRecipient.getText().toString().trim();
            String occasion = binding.etOccasion.getText().toString().trim();
            String interests = binding.etInterests.getText().toString().trim();
            String budget = binding.etBudget.getText().toString().trim();

            if (recipient.isEmpty() || occasion.isEmpty()) {
                Toast.makeText(getContext(), "Заполните обязательные поля", Toast.LENGTH_SHORT).show();
                return;
            }

            String sessionId = requireContext()
                    .getSharedPreferences("giftgenius_prefs", 0)
                    .getString("session_id", "android_" + System.currentTimeMillis());

            viewModel.generateGifts(sessionId, recipient, occasion, interests, budget);
        });
    }
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}