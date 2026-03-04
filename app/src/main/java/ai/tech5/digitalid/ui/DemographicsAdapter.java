package ai.tech5.digitalid.ui;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import com.tech5.safetynet.R;

public class DemographicsAdapter extends
        RecyclerView.Adapter<DemographicsAdapter.ResultHolder> {
    protected static final String TAG = DemographicsAdapter.class.getSimpleName();
    private List<String> list;


    public DemographicsAdapter(List<String> casesList) {
        this.list = casesList;


    }

    @Override
    public int getItemCount() {

        return (list == null ? 0 : list.size());
    }


    @Override
    public void onBindViewHolder(final ResultHolder holder,
                                 final int position) {

        holder.txtDemographic.setText(list.get(position));


    }

    @SuppressLint("InflateParams")
    @Override
    public ResultHolder onCreateViewHolder(ViewGroup viewGroup, int arg1) {

        View view = LayoutInflater.from(viewGroup.getContext()).inflate(
                R.layout.result_row, viewGroup, false);



        return new ResultHolder(view);

    }


    class ResultHolder extends RecyclerView.ViewHolder {

        TextView txtDemographic;


        public ResultHolder(View conView) {
            super(conView);

            txtDemographic = conView.findViewById(R.id.demographic_row);


        }

    }

}
