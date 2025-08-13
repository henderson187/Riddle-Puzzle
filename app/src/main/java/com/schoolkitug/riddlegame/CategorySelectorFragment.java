package com.schoolkitug.riddlegame;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class CategorySelectorFragment extends Fragment {

    private RecyclerView categoryRecyclerView;
    private CategoryAdapter categoryAdapter;
    private QuizData quizData;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_category_selector, container, false);

        categoryRecyclerView = view.findViewById(R.id.category_recycler_view);
        quizData = new QuizData(getContext());

        setupRecyclerView();

        return view;
    }

    private void setupRecyclerView() {
        List<Category> categories = getCategories();
        categoryAdapter = new CategoryAdapter(categories, this::onCategorySelected);

        categoryRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        categoryRecyclerView.setAdapter(categoryAdapter);
    }

    private List<Category> getCategories() {
        return quizData.getCategories();
    }

    private void onCategorySelected(Category category) {
        // Show loading indicator
        Toast.makeText(getContext(), "Loading " + category.getName() + " questions...", Toast.LENGTH_SHORT).show();

        // Get questions for the selected category
        quizData.getQuestionsByCategory(category.getName(), new DailyQuestionManager.DailyQuestionsListener() {
            @Override
            public void onQuestionsReady(List<Question> questions) {
                // Navigate to quiz mode with the questions
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        QuizModeFragment quizFragment = QuizModeFragment.newInstance(category.getName(), questions);

                        getParentFragmentManager().beginTransaction()
                                .replace(R.id.fragment_container, quizFragment)
                                .addToBackStack(null)
                                .commit();
                    });
                }
            }

            @Override
            public void onError(String error) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Error loading questions: " + error, Toast.LENGTH_LONG).show();
                    });
                }
            }
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (quizData != null) {
            quizData.shutdown();
        }
    }
}
