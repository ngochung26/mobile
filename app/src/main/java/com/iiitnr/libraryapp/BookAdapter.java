package com.iiitnr.libraryapp;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import com.firebase.ui.firestore.FirestoreRecyclerAdapter;
import com.firebase.ui.firestore.FirestoreRecyclerOptions;
import com.google.firebase.firestore.FirebaseFirestore;

public class BookAdapter extends FirestoreRecyclerAdapter<Book, BookAdapter.Book> {


    private String key;
    private int mode;

    public BookAdapter(@NonNull FirestoreRecyclerOptions options,String key,int mode) {
        super(options);
        this.key=key;
        this.mode=mode;
    }

    @Override
    protected void onBindViewHolder(@NonNull Book holder, int position, @NonNull com.iiitnr.libraryapp.Book model) {

        holder.bookId.setText("ID: "+String.valueOf(model.getId()));
        holder.bookType.setText("Thể loại: "+model.getType());
        holder.bookAvailable.setText("Còn lại: "+String.valueOf(model.getAvailable()));
        holder.bookName.setText("Tiêu đề: "+model.getTitle());
        holder.bookTotal.setText("Tổng số: "+String.valueOf(model.getTotal()));
        holder.bookRating.setRating(model.getRating());
        holder.ratingText.setText(String.format("%.1f (%d)", model.getRating(), model.getRatingCount()));

        holder.bookRating.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
            @Override
            public void onRatingChanged(RatingBar ratingBar, float rating, boolean fromUser) {
                if (fromUser) {
                    updateRating(model, rating);
                }
            }
        });


          if((!model.getTitle().contains(key))&&(mode==1))
            {
               holder.itemView.setVisibility(View.GONE);
               RecyclerView.LayoutParams layoutParams=(RecyclerView.LayoutParams)holder.itemView.getLayoutParams();
               layoutParams.height=0;
               layoutParams.width=0;
               holder.itemView(layoutParams);
            }
    }

    @NonNull
    @Override
    public Book onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {


        View view= LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.book_view,viewGroup,false);

        return new Book(view);
    }

    class Book extends RecyclerView.ViewHolder
    {

        TextView bookName,bookId,bookType,bookAvailable,bookTotal,ratingText;
        RatingBar bookRating;


        public Book(@NonNull View itemView) {
            super(itemView);
            bookId= itemView.findViewById(R.id.bookId);
            bookAvailable=itemView.findViewById(R.id.bookAvailable);
            bookName=itemView.findViewById(R.id.bookName);
            bookType=itemView.findViewById(R.id.bookType);
            bookTotal=itemView.findViewById(R.id.bookTotal);
            bookRating = itemView.findViewById(R.id.bookRating);
            ratingText = itemView.findViewById(R.id.ratingText);
        }

        public void itemView(Object o) {
        }
    }

    private void updateRating(com.iiitnr.libraryapp.Book model, float newRating) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        float currentRating = model.getRating();
        int currentCount = model.getRatingCount();
        
        float updatedRating = (currentRating * currentCount + newRating) / (currentCount + 1);
        int updatedCount = currentCount + 1;

        db.collection("Book").document(String.valueOf(model.getId()))
                .update("rating", updatedRating, "ratingCount", updatedCount)
                .addOnSuccessListener(aVoid -> {
                    // Success handled by FirestoreRecyclerAdapter UI update
                });
    }
}
