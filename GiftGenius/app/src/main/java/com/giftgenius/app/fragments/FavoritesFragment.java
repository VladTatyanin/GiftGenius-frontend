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
import com.giftgenius.app.databinding.FragmentFavoritesBinding;
import com.giftgenius.app.models.Gift;
import com.giftgenius.app.repository.GiftRepository;
import com.giftgenius.app.viewmodels.GiftViewModel;
import java.util.ArrayList;
import java.util.List;

public class FavoritesFragment extends Fragment {

    private FragmentFavoritesBinding binding;
    private GiftAdapter giftAdapter;
    private GiftViewModel viewModel;
    private List<Gift> favoriteList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFavoritesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupViewModel();
        setupAdapter();
    }

    private void setupViewModel() {
        Application app = (Application) requireContext().getApplicationContext();
        GiftRepository repository = GiftRepository.getInstance(app);
        viewModel = new GiftViewModel(app, repository);
        viewModel.getFavorites().observe(getViewLifecycleOwner(), favorites -> {
            if (favorites != null && !favorites.isEmpty()) {
                favoriteList.clear();
                favoriteList.addAll(favorites);
                giftAdapter.notifyDataSetChanged();
                binding.rvFavorites.setVisibility(View.VISIBLE);
                binding.tvEmptyFavorites.setVisibility(View.GONE);
            } else {
                binding.rvFavorites.setVisibility(View.GONE);
                binding.tvEmptyFavorites.setVisibility(View.VISIBLE);
            }
        });
        viewModel.loadFavorites();
    }

    private void setupAdapter() {
        giftAdapter = new GiftAdapter(favoriteList, gift -> {
            viewModel.toggleFavorite(gift);
            Toast.makeText(getContext(),
                    gift.isFavorite() ? R.string.removed_from_favorites : R.string.added_to_favorites,
                    Toast.LENGTH_SHORT).show();
        });

        binding.rvFavorites.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvFavorites.setAdapter(giftAdapter);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}