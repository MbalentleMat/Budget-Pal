package com.pocketpal.ui.reports;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.*;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.android.material.chip.ChipGroup;
import com.pocketpal.R;
import com.pocketpal.database.AppDatabase;
import com.pocketpal.util.AppUtils;
import com.pocketpal.util.SessionManager;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ReportsFragment extends Fragment {

    private PieChart pieChart;
    private BarChart barChart;
    private ChipGroup chipGroupPeriod;
    private AppDatabase db;
    private SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private String periodStart;
    private String periodEnd;

    private static final String[] CATEGORIES = {
        "Food", "Transport", "Bills", "Entertainment", "Health", "Shopping", "Other"
    };
    private static final int[] CAT_COLORS = {
        0xFFE74C3C, 0xFF3498DB, 0xFF9B59B6, 0xFFE67E22,
        0xFF1ABC9C, 0xFFF39C12, 0xFF95A5A6
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_reports, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db      = AppDatabase.getInstance(requireContext());
        session = new SessionManager(requireContext());

        pieChart       = view.findViewById(R.id.pie_chart);
        barChart       = view.findViewById(R.id.bar_chart);
        chipGroupPeriod = view.findViewById(R.id.chip_group_period);

        // Default period: this month
        periodStart = AppUtils.getMonthStart();
        periodEnd   = AppUtils.getMonthEnd();

        setupPieChart();
        setupBarChart();
        loadChartData();

        chipGroupPeriod.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chip_week) {
                periodStart = AppUtils.getWeekStart();
                periodEnd   = AppUtils.todayString();
            } else if (id == R.id.chip_month) {
                periodStart = AppUtils.getMonthStart();
                periodEnd   = AppUtils.getMonthEnd();
            } else if (id == R.id.chip_last_month) {
                periodStart = AppUtils.getLastMonthStart();
                periodEnd   = AppUtils.getLastMonthEnd();
            } else if (id == R.id.chip_3months) {
                periodStart = AppUtils.get3MonthsAgo();
                periodEnd   = AppUtils.todayString();
            }
            loadChartData();
        });
    }

    private void setupPieChart() {
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.WHITE);
        pieChart.setHoleRadius(50f);
        pieChart.setTransparentCircleRadius(55f);
        pieChart.setDrawCenterText(true);
        pieChart.setCenterText("Spending");
        pieChart.setCenterTextSize(14f);
        pieChart.setCenterTextColor(0xFF1A1A2E);
        pieChart.getLegend().setEnabled(true);
        pieChart.setNoDataText("No expenses recorded");
        pieChart.animateY(800);
    }

    private void setupBarChart() {
        barChart.getDescription().setEnabled(false);
        barChart.setDrawGridBackground(false);
        barChart.getAxisRight().setEnabled(false);
        barChart.getAxisLeft().setTextColor(0xFF5A6275);
        barChart.getAxisLeft().setGridColor(0xFFEEEEEE);
        barChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        barChart.getXAxis().setTextColor(0xFF5A6275);
        barChart.getXAxis().setGridColor(Color.TRANSPARENT);
        barChart.getLegend().setEnabled(false);
        barChart.setNoDataText("No expenses recorded");
        barChart.animateY(800);
    }

    private void loadChartData() {
        int userId = session.getUserId();
        executor.execute(() -> {
            // Pie chart: spending by category
            List<PieEntry> pieEntries = new ArrayList<>();
            List<Integer> colors     = new ArrayList<>();
            for (int i = 0; i < CATEGORIES.length; i++) {
                double amount = db.transactionDao()
                    .getExpenseForCategory(userId, periodStart, periodEnd, CATEGORIES[i]);
                if (amount > 0) {
                    pieEntries.add(new PieEntry((float) amount, CATEGORIES[i]));
                    colors.add(CAT_COLORS[i]);
                }
            }

            // Bar chart: last 7 days daily spending
            List<BarEntry> barEntries   = new ArrayList<>();
            List<String>   barLabels    = new ArrayList<>();
            java.util.Calendar cal = java.util.Calendar.getInstance();
            java.text.SimpleDateFormat sdf =
                new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
            java.text.SimpleDateFormat labelFmt =
                new java.text.SimpleDateFormat("EEE", java.util.Locale.getDefault());
            for (int i = 6; i >= 0; i--) {
                cal.setTime(new java.util.Date());
                cal.add(java.util.Calendar.DAY_OF_YEAR, -i);
                String dateStr = sdf.format(cal.getTime());
                double amount  = db.transactionDao()
                    .getExpenseForPeriod(userId, dateStr, dateStr);
                barEntries.add(new BarEntry(6 - i, (float) amount));
                barLabels.add(labelFmt.format(cal.getTime()));
            }

            if (getActivity() != null) {
                requireActivity().runOnUiThread(() -> {
                    // Update pie chart
                    if (!pieEntries.isEmpty()) {
                        PieDataSet dataSet = new PieDataSet(pieEntries, "");
                        dataSet.setColors(colors);
                        dataSet.setValueTextSize(11f);
                        dataSet.setValueTextColor(Color.WHITE);
                        dataSet.setSliceSpace(2f);
                        PieData pieData = new PieData(dataSet);
                        pieChart.setData(pieData);
                        pieChart.invalidate();
                    } else {
                        pieChart.clear();
                        pieChart.setNoDataText("No expenses in this period");
                    }

                    // Update bar chart
                    BarDataSet barDataSet = new BarDataSet(barEntries, "Daily Spending");
                    barDataSet.setColor(0xFF2E86C1);
                    barDataSet.setValueTextColor(0xFF5A6275);
                    barDataSet.setValueTextSize(10f);
                    BarData barData = new BarData(barDataSet);
                    barData.setBarWidth(0.6f);
                    barChart.setData(barData);
                    barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(barLabels));
                    barChart.getXAxis().setGranularity(1f);
                    barChart.invalidate();
                });
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        executor.shutdown();
    }
}
