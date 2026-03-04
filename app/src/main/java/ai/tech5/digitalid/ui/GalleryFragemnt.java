package ai.tech5.digitalid.ui;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import java.util.ArrayList;

import com.tech5.safetynet.R;
import com.tech5.safetynet.databinding.FragmentGalleryBinding;
import ai.tech5.digitalid.viewmodels.GalleryViewModel;


public class GalleryFragemnt extends Fragment {
    ArrayList<String> list = new ArrayList<>();

    ImagesListingAdapter imagesListingAdapter;

    FragmentGalleryBinding binding;


    @SuppressLint("NotifyDataSetChanged")
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        binding = FragmentGalleryBinding.inflate(inflater, container, false);


        GalleryViewModel galleryViewModel = new ViewModelProvider(GalleryFragemnt.this).get(GalleryViewModel.class);


        StaggeredGridLayoutManager layoutManager = new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);
        layoutManager.setGapStrategy(StaggeredGridLayoutManager.GAP_HANDLING_MOVE_ITEMS_BETWEEN_SPANS);


        binding.recyclerview.setLayoutManager(layoutManager);
        imagesListingAdapter = new ImagesListingAdapter(list);
        binding.recyclerview.setAdapter(imagesListingAdapter);


        binding.recyclerview.addOnItemTouchListener(new RecyclerItemClickListener(requireContext(), (View view, int position) -> {


            String path = list.get(position);
            Bundle bundle = new Bundle();
            bundle.putString("selectedImage", path);


            NavHostFragment.findNavController(GalleryFragemnt.this)
                    .navigate(R.id.action_gallery_fragment_to_decode_fragment, bundle);


        }));


        galleryViewModel.getListOfFiles(requireContext());


        galleryViewModel.getIsLoading().observe(getViewLifecycleOwner(), aBoolean -> {

            if (Boolean.TRUE.equals(aBoolean)) {

                binding.loadingProgress.setVisibility(View.VISIBLE);
                binding.txtEmptyData.setVisibility(View.GONE);
            } else {

                binding.loadingProgress.setVisibility(View.GONE);
            }

        });


        galleryViewModel.getImages().observe(getViewLifecycleOwner(), images -> {

            if (images.isEmpty()) {

                binding.txtEmptyData.setVisibility(View.VISIBLE);

            } else {

                binding.txtEmptyData.setVisibility(View.GONE);
                list.addAll(images);
                imagesListingAdapter.notifyDataSetChanged();


            }

        });


        return binding.getRoot();

    }


}
