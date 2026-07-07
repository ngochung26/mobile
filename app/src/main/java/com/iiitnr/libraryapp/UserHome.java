package com.iiitnr.libraryapp;

import android.content.Intent;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

public class UserHome extends AppCompatActivity implements View.OnClickListener {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_home);
        FirebaseApp.initializeApp(this);
        firebaseAuth=FirebaseAuth.getInstance();
        
        title1=(TextView)findViewById(R.id.title1);
        userPoints=(TextView)findViewById(R.id.userPoints);
        avatarText=(TextView)findViewById(R.id.avatarText);
        
        searchBook1=findViewById(R.id.searchBook1);
        seeBook=findViewById(R.id.seeBook);
        buttonMaps=findViewById(R.id.buttonMaps);
        buttonScan=findViewById(R.id.buttonScan);
        buttonShare=findViewById(R.id.buttonShare);
        logOut1=findViewById(R.id.logOut1);

        db=FirebaseFirestore.getInstance();
        searchBook1.setOnClickListener(this);
        seeBook.setOnClickListener(this);
        buttonMaps.setOnClickListener(this);
        buttonScan.setOnClickListener(this);
        buttonShare.setOnClickListener(this);
        logOut1.setOnClickListener(this);

        fetchUserInfo();
    }


    private TextView title1, userPoints, avatarText;
    private View searchBook1,seeBook,logOut1,buttonMaps,buttonScan,buttonShare;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore db;


    @Override
    public void onClick(View v) {
        if(v==logOut1)
        {
            db.document("User/"+firebaseAuth.getCurrentUser().getEmail()).update("fcmToken",null).addOnCompleteListener(new OnCompleteListener<Void>() {
                @Override
                public void onComplete(@NonNull Task<Void> task) {
                    if(task.isSuccessful())
                    {

                        firebaseAuth.signOut();
                        startActivity(new Intent(getApplicationContext(),SignInActivity.class));
                        finish();

                    }
                    else
                    {
                        Toast.makeText(UserHome.this, "Vui lòng thử lại !", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }

        if(v==searchBook1)
        {
            startActivity(new Intent(getApplicationContext(),SearchBookSet.class));
        }

        if(v==buttonMaps)
        {
            startActivity(new Intent(getApplicationContext(),MapsActivity.class));
        }

        if(v==buttonScan)
        {
            IntentIntegrator integrator = new IntentIntegrator(this);
            integrator.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE);
            integrator.setPrompt("Quét mã QR của sách");
            integrator.setCameraId(0);
            integrator.setBeepEnabled(true);
            integrator.setBarcodeImageEnabled(true);
            integrator.setOrientationLocked(true); // Lock orientation to portrait
            integrator.setCaptureActivity(com.journeyapps.barcodescanner.CaptureActivity.class);
            integrator.initiateScan();
        }

        if(v==buttonShare)
        {
            startActivity(new Intent(getApplicationContext(),AdminAddBook.class));
        }

        if(v==seeBook)
        {
            startActivity(new Intent(getApplicationContext(),UserSeeMyBooks.class));
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if(result != null) {
            if(result.getContents() == null) {
                Toast.makeText(this, "Đã hủy", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Đã quét: " + result.getContents(), Toast.LENGTH_LONG).show();
                // Here you can add logic to open book details based on scanned ID
                try {
                    int bid = Integer.parseInt(result.getContents());
                    Intent i = new Intent(this, SearchBook.class);
                    i.putExtra("id", 2); // Mode 2 in SearchBook is search by bid (whereEqualTo("id", bid))
                    i.putExtra("bid", bid);
                    startActivity(i);
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Nội dung mã QR không hợp lệ", Toast.LENGTH_SHORT).show();
                }
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }

    private void fetchUserInfo() {
        if (firebaseAuth.getCurrentUser() != null) {
            db.collection("User").document(firebaseAuth.getCurrentUser().getEmail())
                    .addSnapshotListener((documentSnapshot, e) -> {
                        if (documentSnapshot != null && documentSnapshot.exists()) {
                            String name = documentSnapshot.getString("name");
                            Long points = documentSnapshot.getLong("points");
                            
                            if (name != null) {
                                title1.setText(name + " 👋");
                                // Generate simple initials for avatar
                                String[] parts = name.split(" ");
                                if (parts.length > 1) {
                                    avatarText.setText((parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase());
                                } else {
                                    avatarText.setText(name.substring(0, Math.min(2, name.length())).toUpperCase());
                                }
                            }
                            
                            if (points != null) {
                                userPoints.setText(String.valueOf(points));
                            }
                        }
                    });
        }
    }
}
