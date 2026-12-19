using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.ChangeTracking;
using Microsoft.EntityFrameworkCore.Storage;
using Rezolvare.Database_Layer.Context;
using Rezolvare.Database_Layer.Model;

namespace Rezolvare.UI_Layer;

public partial class Form1 : Form
{
    private AppDbContext _db = new();

    public Form1()
    {
        InitializeComponent();

        // Make the columns stretch to fill the empty space
        dgvDirectors.AutoSizeColumnsMode = DataGridViewAutoSizeColumnsMode.Fill;
        dgvMovies.AutoSizeColumnsMode = DataGridViewAutoSizeColumnsMode.Fill;

        LoadDirectors();
    }

    private void LoadDirectors()
    {
        try
        {
            _db = new AppDbContext();
            dgvDirectors.DataSource = _db.Directors.ToList();
            dgvDirectors.Columns["movies"].Visible = false;

            dgvDirectors.Invalidate();
        }
        catch (Exception ex)
        {
            MessageBox.Show("Error loading directors: " + ex.Message);
        }
    }

    // Gets soft-deleted movies
    private void LoadDeletedMovies()
    {
        try
        {
            _db = new AppDbContext();
            List<Movie> deletedMovies = _db.Movies
                .IgnoreQueryFilters()
                .Where(m => m.isDeleted)
                .ToList();

            // Unhook selection event so we don't trigger queries when we clear the selection
            dgvDirectors.SelectionChanged -= dgvDirectors_SelectionChanged;
            dgvDirectors.ClearSelection();
            dgvDirectors.SelectionChanged += dgvDirectors_SelectionChanged;

            dgvMovies.DataSource = deletedMovies;
        }
        catch (Exception ex)
        {
            MessageBox.Show("Error loading deleted movies: " + ex.Message);
        }
    }
    
    private void btnRefresh_Click(object sender, EventArgs e)
    {
        try
        {
            LoadDirectors();
            dgvMovies.DataSource = null;

            txtTitle.Clear();
            txtYear.Clear();
        }
        catch (Exception ex)
        {
            MessageBox.Show("Error refreshing data: " + ex.Message);
        }
    }

    private void dgvDirectors_SelectionChanged(object sender=null, EventArgs e=null)
    {
        if (dgvDirectors.CurrentRow != null && dgvDirectors.CurrentRow.Cells["id"].Value != DBNull.Value)
            try
            {
                _db = new AppDbContext();
                Director selectedDirector = _db.Directors.FirstOrDefault(d => d.id == ((Director)dgvDirectors.CurrentRow.DataBoundItem).id);
                
                if (selectedDirector != null)
                    dgvMovies.DataSource = selectedDirector.movies.ToList();

                btnHardDelete.Visible = false;
                btnDelete.Text = "Delete";
            }
            catch (Exception ex)
            {
                MessageBox.Show("Error loading movies: " + ex.Message);
            }
    }

    private void btnAdd_Click(object sender, EventArgs e)
    {
        using (IDbContextTransaction transaction = _db.Database.BeginTransaction())
            try
            {
                String title = txtTitle.Text;

                // Validations: 
                // Make sure directed is selected
                if (dgvDirectors.CurrentRow == null)
                {
                    MessageBox.Show("Please select a director first!");
                    return;
                }

                // Make sure fields aren't empty
                if (string.IsNullOrWhiteSpace(title) || string.IsNullOrWhiteSpace(txtYear.Text))
                {
                    MessageBox.Show("Please fill in both the Movie Title and Release Year!");
                    return;
                }

                // Make sure the year is an actual number
                if (!int.TryParse(txtYear.Text, out int releaseYear))
                {
                    MessageBox.Show("Release Year must be a whole number!");
                    return;
                }

                // Make sure the year is valid
                if (releaseYear < 1888 || releaseYear > DateTime.Now.Year + 5)
                {
                    MessageBox.Show("Invalid year! Movies must be between 1888 and the near future!");
                    return;
                }

                // Add the movie
                Director selectedDirector = (Director)dgvDirectors.CurrentRow.DataBoundItem;

                var newMovie = new Movie()
                {
                    title = title,
                    release_year = releaseYear,
                    id_director = selectedDirector.id
                };

                _db.Movies.Add(newMovie); // stage
                _db.SaveChanges(); // execute the SQL

                transaction.Commit();

                LoadDirectors();
                txtTitle.Clear();
                txtYear.Clear();
            }
            catch (Exception ex)
            {
                transaction.Rollback(); // undo if fails
                MessageBox.Show("Error adding movie: " + ex.Message);
            }
    }

    private void btnUpdate_Click(object sender, EventArgs e)
    {
        using (IDbContextTransaction transaction = _db.Database.BeginTransaction())
            try
            {
                String title = txtTitle.Text;

                // Validations:
                // Make sure movie is selected
                if (dgvMovies.CurrentRow == null)
                {
                    MessageBox.Show("Please select a movie to update!");
                    return;
                }

                // Make sure fields aren't empty
                if (string.IsNullOrWhiteSpace(title) || string.IsNullOrWhiteSpace(txtYear.Text))
                {
                    MessageBox.Show("Please fill in both the Movie Title and Release Year!");
                    return;
                }

                // Make sure the year is an actual number
                if (!int.TryParse(txtYear.Text, out int releaseYear))
                {
                    MessageBox.Show("Release Year must be a whole number!");
                    return;
                }

                // Make sure the year is valid
                if (releaseYear < 1888 || releaseYear > DateTime.Now.Year + 5)
                {
                    MessageBox.Show("Invalid year! Movies must be between 1888 and the near future!");
                    return;
                }

                // Update the movie
                Movie selectedMovie = (Movie)dgvMovies.CurrentRow.DataBoundItem;

                selectedMovie.title = title;
                selectedMovie.release_year = releaseYear;

                _db.SaveChanges();
                transaction.Commit();

                LoadDirectors();
            }
            catch (Exception ex)
            {
                transaction.Rollback();
                MessageBox.Show("Error updating movie: " + ex.Message);
            }
    }

    private void btnDelete_Click(object sender, EventArgs e)
    {
        btnRestoreOrDelete_Click(sender, e);
    }

    private void dgvMovies_SelectionChanged(object sender, EventArgs e)
    {
        // Copy movie details in the textboxes
        if (dgvMovies.CurrentRow != null && dgvMovies.CurrentRow.Cells["title"].Value != DBNull.Value)
        {
            txtTitle.Text = dgvMovies.CurrentRow.Cells["title"].Value.ToString();
            txtYear.Text = dgvMovies.CurrentRow.Cells["release_year"].Value.ToString();
        }
    }

    private void txtTitle_TextChanged(object sender, EventArgs e)
    {
        Size textSize = TextRenderer.MeasureText(txtTitle.Text, txtTitle.Font);

        int newWidth = textSize.Width + 10;

        int minWidth = 135;
        int maxWidth = 400;

        if (newWidth < minWidth)
        {
            txtTitle.Width = minWidth;
        }
        else if (newWidth > maxWidth)
        {
            txtTitle.Width = maxWidth;
        }
        else
        {
            txtTitle.Width = newWidth;
        }
    }

    private void txtSearch_TextChanged(object sender, EventArgs e)
    {
        Size textSize = TextRenderer.MeasureText(txtSearch.Text, txtSearch.Font);

        int newWidth = textSize.Width + 10;

        int minWidth = 135;
        int maxWidth = 400;

        if (newWidth < minWidth)
        {
            txtSearch.Width = minWidth;
        }
        else if (newWidth > maxWidth)
        {
            txtSearch.Width = maxWidth;
        }
        else
        {
            txtSearch.Width = newWidth;
        }
    }

    private void btnSearch_Click(object sender, EventArgs e)
    {
        try
        {
            if (dgvDirectors.CurrentRow == null)
            {
                MessageBox.Show("Please select a director first!");
                return;
            }

            var selectedDirector = (Director)dgvDirectors.CurrentRow.DataBoundItem;
            string query = txtSearch.Text.Trim();

            // If it's empty, just load the movies normally
            if (string.IsNullOrEmpty(query))
            {
                dgvMovies.DataSource = selectedDirector.movies.ToList();
            }
            else
            {
                dgvMovies.DataSource = selectedDirector.movies
                    .Where(m => m.title.Contains(query, StringComparison.OrdinalIgnoreCase))
                    .ToList();
            }
        }
        catch (Exception ex)
        {
            MessageBox.Show("Error searching movie: " + ex.Message);
        }
    }

    private void btnSimulateConflict_Click(object sender, EventArgs e)
    {
        using (AppDbContext contextA = new AppDbContext())
        {
            using (AppDbContext contextB = new AppDbContext())
            {
                try
                {
                    Movie movieA = contextA.Movies.FirstOrDefault(m => m.id == 1);
                    Movie movieB = contextB.Movies.FirstOrDefault(m => m.id == 1);

                    if (movieA == null || movieB == null)
                    {
                        MessageBox.Show("Target movie not found!");
                        return;
                    }

                    // Both users have version 1
                    movieA.title = "Inception - Ed. " + DateTime.Now.Millisecond;
                    contextA.SaveChanges(); // A changed version to version 2

                    // Updating while still having version 1
                    movieB.release_year = (movieB.release_year == 2011) ? 2010 : 2011;
                    contextB.SaveChanges(); // This will fail

                    MessageBox.Show("Update successful!");
                }
                catch (DbUpdateConcurrencyException ex)
                {
                    HandleConcurrencyConflict(ex);
                }
                catch (Exception ex)
                {
                    MessageBox.Show("An unexpected error occured: " + ex.Message);
                }
            }
        }
    }

    private void HandleConcurrencyConflict(DbUpdateConcurrencyException ex)
    {
        Console.WriteLine($"[DEBUG] Concurrency conflict detected: {ex.Message}");

        EntityEntry entry = ex.Entries.Single();
        PropertyValues proposedValues = entry.CurrentValues; // What user B wanted to save
        PropertyValues databaseValues = entry.GetDatabaseValues(); // What is actually in the database

        if (databaseValues == null)
        {
            MessageBox.Show("The movie you are tying to edit has been deleted by another user", "Conflict Detected");
            return;
        }

        Movie databaseMovie = (Movie)databaseValues.ToObject();

        string message = $"Another user has modified this movie record while you were editing it. \n\n" +
                         $"Current Database Title: {databaseMovie.title}\n" +
                         $"Current Database Year: {databaseMovie.release_year}\n\n" +
                         $"What would you like to do?\n" +
                         $"[Yes] = Reload data (Discard your changes and fetch current info) \n" +
                         $"[No] = Force update (Overwrite the other user's changes with your data) \n" +
                         $"[Cancel] = Cancel operation completely";

        DialogResult result = MessageBox.Show(message, "Concurrency Conflict Detected", MessageBoxButtons.YesNoCancel,
            MessageBoxIcon.Warning);

        switch (result)
        {
            case DialogResult.Yes:
                entry.Reload();

                LoadDirectors();
                // MessageBox.Show("Data has been successfully reloaded with the newest database values");
                break;
            case DialogResult.No:
                // Update original values to match current database version token to pass the safety check
                entry.OriginalValues.SetValues(databaseValues);
                DbContext context = entry.Context;
                context.SaveChanges();

                LoadDirectors();
                // MessageBox.Show("Data was updated using your local changes");
                break;
            case DialogResult.Cancel:
                // MessageBox.Show("Operation canceled. Your changes were not saved");
                break;
        }
    }

    private void btnRestoreOrDelete_Click(object sender, EventArgs e)
    {
        if (dgvMovies.CurrentRow == null)
        {
            MessageBox.Show("Please select a movie first");
            return;
        }

        try
        {
            int selectedId = ((Movie)dgvMovies.CurrentRow.DataBoundItem).id;
            Movie selectedMovie = _db.Movies.IgnoreQueryFilters().FirstOrDefault(m => m.id == selectedId);

            if (selectedMovie == null) return;
            
            if (selectedMovie.isDeleted)
            {
                selectedMovie.isDeleted = false;
                selectedMovie.DeletedAt = null;
                selectedMovie.DeletedBy = null;

                _db.SaveChanges();
                LoadDeletedMovies();
            }
            else
            {
                DialogResult result = MessageBox.Show("Are you sure you want to delete this movie?", "Confirm deletion",
                    MessageBoxButtons.YesNo, MessageBoxIcon.Warning);

                if (result == DialogResult.Yes)
                {
                    selectedMovie.isDeleted = true;
                    selectedMovie.DeletedAt = DateTime.Now;
                    selectedMovie.DeletedBy = "Admin_User";

                    _db.SaveChanges();
                    LoadDirectors();
                }
            }
        }
        catch (Exception ex)
        {
            MessageBox.Show("Error executing operation: " + ex.Message);
        }
    }

    private void btnHardDelete_Click(object sender, EventArgs e)
    {
        if (dgvMovies.CurrentRow == null)
        {
            MessageBox.Show("Please select a movie first");
            return;
        }

        try
        {
            int selectedId = ((Movie)dgvMovies.CurrentRow.DataBoundItem).id;
            
            Movie selectedMovie = _db.Movies.IgnoreQueryFilters().FirstOrDefault(m => m.id == selectedId);

            if (selectedMovie == null) return;
            
            if (!selectedMovie.isDeleted)
            {
                MessageBox.Show("Only soft-deleted movies can be permanently hard-deleted");
                return;
            }

            DialogResult result = MessageBox.Show(
                "Are you sure you want to permanently delete this movie? This action cannot be undone",
                "Confirm deletion",
                MessageBoxButtons.YesNo, MessageBoxIcon.Warning);

            if (result == DialogResult.Yes)
            {
                _db.Movies.Remove(selectedMovie);
                _db.SaveChanges();
                LoadDeletedMovies();
            }
        }
        catch (Exception ex)
        {
            MessageBox.Show("Error hard-deleting record: " + ex.Message);
        }
    }

    private void btnDeletedMovies_Click(object sender, EventArgs e)
    {
        LoadDeletedMovies();
        btnDelete.Text = "Restore";
        btnHardDelete.Visible = true;
    }
}