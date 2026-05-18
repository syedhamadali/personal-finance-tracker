package com.example.expensewise;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.core.content.ContextCompat;
import com.example.expensewise.model.TransactionApi;
import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    private List<TransactionApi> transactions;
    private OnTransactionClickListener listener;

    public interface OnTransactionClickListener {
        void onTransactionClick(TransactionApi transaction);
    }

    public TransactionAdapter(List<TransactionApi> transactions, OnTransactionClickListener listener) {
        this.transactions = transactions;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TransactionApi transaction = transactions.get(position);
        
        holder.txtTitle.setText(transaction.getCategory() != null ? transaction.getCategory().getName() : "Unknown");
        holder.txtSubtitle.setText(transaction.getNote() != null ? transaction.getNote() : "No note");
        
        String sign = transaction.getType().equals("income") ? "+" : "-";
        String symbol = new com.example.expensewise.utils.PreferenceManager(holder.itemView.getContext()).getCurrencySymbol();
        holder.txtAmount.setText(sign + symbol + " " + String.format("%.2f", transaction.getAmount()));
        
        if (transaction.getType().equals("income")) {
            holder.txtAmount.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.income));
        } else {
            holder.txtAmount.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.expense));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTransactionClick(transaction);
            }
        });
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    public void setTransactions(List<TransactionApi> transactions) {
        this.transactions = transactions;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle, txtSubtitle, txtAmount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txt_transaction_title);
            txtSubtitle = itemView.findViewById(R.id.txt_transaction_subtitle);
            txtAmount = itemView.findViewById(R.id.txt_transaction_amount);
        }
    }
}
