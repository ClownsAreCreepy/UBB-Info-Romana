using System.Data;

namespace Filme;

public partial class Form1 : Form
{
    private DatabaseManager _dbManager = new DatabaseManager();

    public Form1()
    {
        InitializeComponent();

        // Make the columns stretch to fill the empty space
        dgvDirectors.AutoSizeColumnsMode = DataGridViewAutoSizeColumnsMode.Fill;
        dgvMovies.AutoSizeColumnsMode = DataGridViewAutoSizeColumnsMode.Fill;
        
        try
        {
            DataTable directorsTable = _dbManager.GetDirectors();

            dgvDirectors.DataSource = directorsTable;
        }
        catch (Exception ex)
        {
            Console.WriteLine("Error loading directors: " + ex.Message);
        }
    }

    private void btnRefresh_Click(object sender, EventArgs e)
    {
        try
        {
            dgvDirectors.DataSource = _dbManager.GetDirectors();
            dgvMovies.DataSource = null;

            txtTitle.Clear();
            txtYear.Clear();

            MessageBox.Show("Database refreshed successfully!");
        }
        catch (Exception ex)
        {
            MessageBox.Show("Error refreshing data: " + ex.Message);
        }
    }

    private void dgvDirectors_SelectionChanged(object sender, EventArgs e)
    {
        if (dgvDirectors.CurrentRow != null && dgvDirectors.CurrentRow.Cells["id"].Value != DBNull.Value)
            try
            {
                int selectedDirectorId = Convert.ToInt32(dgvDirectors.CurrentRow.Cells["id"].Value);

                DataTable moviesTable = _dbManager.GetMoviesByDirector(selectedDirectorId);

                dgvMovies.DataSource = moviesTable;
            }
            catch (Exception ex)
            {
                MessageBox.Show("Error loading movies: " + ex.Message);
            }
    }

    private void btnAdd_Click(object sender, EventArgs e)
    {
        try
        {
            // Validations: 
            // Make sure directed is selected
            if (dgvDirectors.CurrentRow == null)
            {
                MessageBox.Show("Please select a director first!");
                return;
            }

            // Make sure fields aren't empty
            if (string.IsNullOrWhiteSpace(txtTitle.Text) || string.IsNullOrWhiteSpace(txtYear.Text))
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
            int selectedDirectorId = Convert.ToInt32(dgvDirectors.CurrentRow.Cells["id"].Value);
            ;

            _dbManager.AddMovie(txtTitle.Text, releaseYear, selectedDirectorId);
            MessageBox.Show("Movie added successfully!");

            txtTitle.Clear();
            txtYear.Clear();
        }
        catch (Exception ex)
        {
            MessageBox.Show("Error adding movie: " + ex.Message);
        }
    }

    private void btnUpdate_Click(object sender, EventArgs e)
    {
        try
        {
            // Validations:
            // Make sure movie is selected
            if (dgvMovies.CurrentRow == null)
            {
                MessageBox.Show("Please select a movie to update!");
                return;
            }

            // Make sure fields aren't empty
            if (string.IsNullOrWhiteSpace(txtTitle.Text) || string.IsNullOrWhiteSpace(txtYear.Text))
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
            int selectedMovieId = Convert.ToInt32(dgvMovies.CurrentRow.Cells["id"].Value);

            _dbManager.UpdateMovie(selectedMovieId, txtTitle.Text, releaseYear);
            MessageBox.Show("Movie updated successfully!");
        }
        catch (Exception ex)
        {
            MessageBox.Show("Error updating movie: " + ex.Message);
        }
    }

    private void btnDelete_Click(object sender, EventArgs e)
    {
        try
        {
            // Make sure a movie is selected
            if (dgvMovies.CurrentRow == null)
            {
                MessageBox.Show("Please select a movie to delete!");
                return;
            }

            DialogResult result = MessageBox.Show("Are you sure you want to delete this movie?", "Confirm deletion",
                MessageBoxButtons.YesNo, MessageBoxIcon.Warning);

            if (result == DialogResult.Yes)
            {
                int selectedMovieId = Convert.ToInt32(dgvMovies.CurrentRow.Cells["id"].Value);
                _dbManager.DeleteMovie(selectedMovieId);

                txtTitle.Clear();
                txtYear.Clear();
            }
        }
        catch (Exception ex)
        {
            MessageBox.Show("Error deleting movie: " + ex.Message);
        }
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

            int selectedDirectorId = Convert.ToInt32(dgvDirectors.CurrentRow.Cells["id"].Value);
            string query = txtSearch.Text.Trim();
            
            // If it's empty, just load the movies normally
            if (string.IsNullOrEmpty(query))
            {
                dgvMovies.DataSource = _dbManager.GetMoviesByDirector(selectedDirectorId);
            }
            else
            {
                dgvMovies.DataSource = _dbManager.SearchMovies(selectedDirectorId, query);
            }
        }
        catch (Exception ex)
        {
            MessageBox.Show("Error searching movie: " + ex.Message);
        }
    }
}