package com.example.petcareandroid;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.petcareandroid.model.Comment;
import com.example.petcareandroid.model.Company;
import com.example.petcareandroid.model.User;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class CompanyActivity extends AppCompatActivity {
    private int companyId;
    private User currentUser;
    private final List<Comment> flatComments = new ArrayList<>();
    private final List<String> lines = new ArrayList<>();
    private Comment selectedComment;
    private EditText commentField;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_company);
        companyId = getIntent().getIntExtra("company_id", 0);
        currentUser = new SessionManager(this).getCurrentUser();
        commentField = findViewById(R.id.commentField);

        ListView commentsList = findViewById(R.id.commentsList);
        commentsList.setOnItemClickListener((parent, view, position, id) -> {
            selectedComment = flatComments.get(position);
            if (selectedComment.getAuthor().getId() == currentUser.getId()) {
                commentField.setText(selectedComment.getText());
            }
        });

        Utils.runRequest(this, Utils.HOME_URL + "/api/companies/" + companyId, null, "GET", response -> {
            if (!Utils.isOk(response)) return;
            Company company = Utils.getGson().fromJson(response, Company.class);
            ((TextView) findViewById(R.id.companyInfo)).setText(company.toString());
        });
        Utils.runRequest(this, Utils.HOME_URL + "/api/users/" + companyId + "/rating", null, "GET", response -> {
            if (!Utils.isOk(response)) return;
            TextView ratingText = findViewById(R.id.ratingText);
            if (Double.parseDouble(response) == 0) {
                ratingText.setText(R.string.no_reviews);
            } else {
                ratingText.setText(getString(R.string.rating, response));
            }
        });
        loadComments();
    }

    private void loadComments() {
        Utils.runRequest(this, Utils.HOME_URL + "/api/companies/" + companyId + "/comments", null, "GET", response -> {
            flatComments.clear();
            lines.clear();
            selectedComment = null;
            if (Utils.isOk(response)) {
                Type type = new TypeToken<List<Comment>>() {}.getType();
                List<Comment> topComments = Utils.getGson().fromJson(response, type);
                addComments(topComments, 0);
            }
            ListView commentsList = findViewById(R.id.commentsList);
            commentsList.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, lines));
        });
    }

    private void addComments(List<Comment> comments, int depth) {
        if (comments == null) return;
        for (Comment comment : comments) {
            StringBuilder indent = new StringBuilder();
            for (int i = 0; i < depth; i++) indent.append("      ");
            flatComments.add(comment);
            lines.add(indent + (depth > 0 ? "> " : "") + comment);
            addComments(comment.getReplies(), depth + 1);
        }
    }

    private void postComment(Integer parentId) {
        if (commentField.getText().toString().isEmpty()) return;
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("companyId", String.valueOf(companyId));
        if (parentId != null) jsonObject.addProperty("parentId", String.valueOf(parentId));
        jsonObject.addProperty("text", commentField.getText().toString());
        Utils.runRequest(this, Utils.HOME_URL + "/api/comments", jsonObject.toString(), "POST", response -> {
            commentField.setText("");
            loadComments();
        });
    }

    public void addComment(View view) {
        postComment(null);
    }

    public void replyComment(View view) {
        if (selectedComment != null) postComment(selectedComment.getId());
    }

    public void clearComment(View view) {
        commentField.setText("");
        selectedComment = null;
    }

    public void editComment(View view) {
        if (selectedComment == null || selectedComment.getAuthor().getId() != currentUser.getId()) {
            Toast.makeText(this, R.string.only_own_comment, Toast.LENGTH_SHORT).show();
            return;
        }
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("text", commentField.getText().toString());
        Utils.runRequest(this, Utils.HOME_URL + "/api/comments/" + selectedComment.getId(), jsonObject.toString(), "PUT", response -> {
            commentField.setText("");
            loadComments();
        });
    }
}
