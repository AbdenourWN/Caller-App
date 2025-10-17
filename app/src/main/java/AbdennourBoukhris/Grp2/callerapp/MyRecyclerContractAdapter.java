package AbdennourBoukhris.Grp2.callerapp;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.Manifest;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MyRecyclerContractAdapter extends RecyclerView.Adapter<MyRecyclerContractAdapter.MyViewHolder> implements Filterable {

    Context context;
    ArrayList<Contact> contactList;
    ArrayList<Contact> contactListFull;

    public MyRecyclerContractAdapter(Context context, ArrayList<Contact> contactList) {
        this.context = context;
        this.contactList = contactList;
        this.contactListFull = new ArrayList<>(contactList);
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.view_contact, parent, false);
        return new MyViewHolder(v);

    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        Contact contact = contactList.get(position);
        holder.idName_vc.setText(contact.getName());
        holder.idPseudo_vc.setText(contact.getPseudo());
        holder.idNumber_vc.setText(contact.getNumber());

    }

    @Override
    public int getItemCount() {
        return contactList.size();
    }

    @Override
    public Filter getFilter() {
        return contactFilter;
    }

    private final Filter contactFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            ArrayList<Contact> filteredList = new ArrayList<>();

            if (constraint == null || constraint.length() == 0) {
                filteredList.addAll(contactListFull);
            } else {
                String filterPattern = constraint.toString().toLowerCase().trim();
                for (Contact item : contactListFull) {
                    if (item.toString().toLowerCase().contains(filterPattern)) {
                        filteredList.add(item);
                    }
                }
            }

            FilterResults results = new FilterResults();
            results.values = filteredList;
            return results;
        }

        @SuppressLint("NotifyDataSetChanged")
        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            contactList.clear();
            contactList.addAll((ArrayList) results.values);
            notifyDataSetChanged();
        }
    };

    public class MyViewHolder extends RecyclerView.ViewHolder {
        TextView idName_vc, idPseudo_vc, idNumber_vc;
        ImageView btnCall, btnEdit, btnDelete;

        @SuppressLint("NotifyDataSetChanged")
        public MyViewHolder(@NonNull View convertView) {
            super(convertView);
            this.idName_vc = convertView.findViewById(R.id.idName_vc);
            this.idPseudo_vc = convertView.findViewById(R.id.idPseudo_vc);
            this.idNumber_vc = convertView.findViewById(R.id.idNumber_vc);

            this.btnCall = convertView.findViewById(R.id.idPhone_vc);
            this.btnEdit = convertView.findViewById(R.id.idEdit_vc);
            this.btnDelete = convertView.findViewById(R.id.idDelete_vc);


            btnCall.setOnClickListener(v -> {
                int index = getAdapterPosition();
                Contact contact = contactList.get(index);
                String phoneNumber = contact.getNumber();
//                Intent dialIntent = new Intent(Intent.ACTION_DIAL);
//                dialIntent.setData(Uri.parse("tel:" + phoneNumber));
//                context.startActivity(dialIntent);

                Intent callIntent = new Intent(Intent.ACTION_CALL);
                callIntent.setData(Uri.parse("tel:" + phoneNumber));

                if (ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE)
                        != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions((Activity) context,
                            new String[]{Manifest.permission.CALL_PHONE}, 1);
                } else {
                    context.startActivity(callIntent);
                }
            });

            this.btnEdit.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position == RecyclerView.NO_POSITION) return;
                final Contact contact = contactList.get(position);

                View dialogView = LayoutInflater.from(context).inflate(R.layout.view_dialog, null);

                final EditText editName = dialogView.findViewById(R.id.edName_vd);
                final EditText editPseudo = dialogView.findViewById(R.id.edPseudo_vd);
                final EditText editNumber = dialogView.findViewById(R.id.edPhone_vd);

                editName.setText(contact.getName());
                editPseudo.setText(contact.getPseudo());
                editNumber.setText(contact.getNumber());

                new MaterialAlertDialogBuilder(context, R.style.CustomMaterialDialog)
                        .setTitle("Modify Contact")
                        .setView(dialogView)
                        .setPositiveButton("Save", (dialog, which) -> {

                            String newName = editName.getText().toString().trim();
                            String newPseudo = editPseudo.getText().toString().trim();
                            String newNumber = editNumber.getText().toString().trim();

                            if (newName.isEmpty() || newNumber.isEmpty()) {
                                Toast.makeText(context, "Name and number cannot be empty", Toast.LENGTH_SHORT).show();
                                return;
                            }

                            contact.setName(newName);
                            contact.setPseudo(newPseudo);
                            contact.setNumber(newNumber);

                            ExecutorService executor = Executors.newSingleThreadExecutor();
                            Handler handler = new Handler(Looper.getMainLooper());
                            executor.execute(() -> {
                                AppDatabase.getDatabase(context).contactDao().update(contact);
                                handler.post(() -> {
                                    notifyItemChanged(getAdapterPosition());
                                    Toast.makeText(context, "Contact Updated", Toast.LENGTH_SHORT).show();
                                });
                            });
                        })
                        .setNegativeButton("Cancel", null) // Does nothing, just closes the dialog
                        .show();
            });

            this.btnDelete.setOnClickListener(v -> {
                int index = getAdapterPosition();
                Contact contact = contactList.get(index);
                if (index != RecyclerView.NO_POSITION) {
                    new MaterialAlertDialogBuilder(context, R.style.CustomMaterialDialog)
                            .setTitle("Delete Contact")
                            .setMessage("Are you sure you want to delete " + contact.getName() + "?")
                            .setPositiveButton("Yes", (dialog, which) -> {
                                ExecutorService executor = Executors.newSingleThreadExecutor();
                                Handler handler = new Handler(Looper.getMainLooper());
                                executor.execute(() -> {
                                    AppDatabase.getDatabase(context).contactDao().delete(contact);
                                    // Post UI updates back to the main thread
                                    handler.post(() -> {
                                        contactListFull.remove(contact);
                                        contactList.remove(index);
                                        notifyItemRemoved(index);
                                        Toast.makeText(context, "Contact deleted", Toast.LENGTH_SHORT).show();
                                    });
                                });
                            })
                            .setNegativeButton("No", null)
                            .show();
                }

            });

        }

    }
}