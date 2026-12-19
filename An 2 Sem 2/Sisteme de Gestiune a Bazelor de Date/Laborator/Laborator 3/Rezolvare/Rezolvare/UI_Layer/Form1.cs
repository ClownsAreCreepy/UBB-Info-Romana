using Microsoft.EntityFrameworkCore.Storage;
using System.Diagnostics;
using Microsoft.Data.SqlClient;
using Microsoft.Extensions.Configuration;
using System.Text;
using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.Caching.Memory;
using Rezolvare.Database_Layer.Context;
using Rezolvare.Database_Layer.Model;

namespace Rezolvare.UI_Layer;

public partial class Form1 : Form
{
    private AppDbContext _db = new AppDbContext();
    private static IMemoryCache _cache = new MemoryCache(new MemoryCacheOptions());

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
            // Define a unique key for our cache item
            string cacheKey = "directorsList";

            // Check if the cache already has our list
            if (!_cache.TryGetValue(cacheKey, out List<Director> cachedDirectors))
            {
                // The data wasn't in RAM, so we must go to the database
                cachedDirectors = _db.Directors.ToList();

                // Setup rules for the cache (keep it in RAM for 5 minutes)
                MemoryCacheEntryOptions cacheOptions = new MemoryCacheEntryOptions()
                    .SetAbsoluteExpiration(TimeSpan.FromMinutes(5));
            
                // Save it to the cache for next time
                _cache.Set(cacheKey, cachedDirectors, cacheOptions);
                Console.WriteLine("Loaded directors from the database and saved to cache");
            }
            else
            {
                Console.WriteLine("Loaded directors instantly from the RAM cache");
            }

            dgvDirectors.DataSource = cachedDirectors;

            dgvDirectors.Columns["movies"].Visible = false;
            
        }
        catch (Exception ex)
        {
            MessageBox.Show("Error loading directors: " + ex.Message);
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

    private void dgvDirectors_SelectionChanged(object sender, EventArgs e)
    {
        if (dgvDirectors.CurrentRow != null && dgvDirectors.CurrentRow.Cells["id"].Value != DBNull.Value)
            try
            {
                Director selectedDirector = (Director)dgvDirectors.CurrentRow.DataBoundItem;

                // Define a unique key for our cache item
                string cacheKey = $"movies_for_director_{selectedDirector.id}";

                // Check if the cache already has our list
                if (!_cache.TryGetValue(cacheKey, out List<Movie> cachedMovies))
                {
                    // The data wasn't in RAM, so we must go to the database
            
                    // Fetch from EF Core
                    cachedMovies = selectedDirector.movies.ToList();
                    
                    // Setup rules for the cache (keep it in RAM for 5 minutes)
                    MemoryCacheEntryOptions cacheOptions = new MemoryCacheEntryOptions()
                        .SetAbsoluteExpiration(TimeSpan.FromMinutes(5));
            
                    // Save it to the cache for next time
                    _cache.Set(cacheKey, cachedMovies, cacheOptions);
                    Console.WriteLine($"Loaded {selectedDirector.nume}'s movies from the database and saved to cache");
                }
                else
                {
                    Console.WriteLine($"Loaded {selectedDirector.nume}'s movies instantly from the RAM cache");
                }
                
                dgvMovies.DataSource = cachedMovies;

                // Hide the navigation property
                if (dgvMovies.Columns["Director"] != null)
                {
                    dgvMovies.Columns["Director"].Visible = false;
                }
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

                // Remove from cache so that we can get a fresh batch
                _cache.Remove($"movies_for_director_{selectedDirector.id}");
                dgvMovies.DataSource = selectedDirector.movies.ToList();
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

                // Remove from cache so that we can get a fresh batch
                Director selectedDirector = (Director)dgvDirectors.CurrentRow.DataBoundItem;
                _cache.Remove($"movies_for_director_{selectedDirector.id}");
                dgvMovies.Refresh();
            }
            catch (Exception ex)
            {
                transaction.Rollback();
                MessageBox.Show("Error updating movie: " + ex.Message);
            }
    }

    private void btnDelete_Click(object sender, EventArgs e)
    {
        using (IDbContextTransaction transaction = _db.Database.BeginTransaction())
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
                    var selectedMovie = (Movie)dgvMovies.CurrentRow.DataBoundItem;

                    _db.Movies.Remove(selectedMovie);
                    _db.SaveChanges();
                    transaction.Commit();

                    txtTitle.Clear();
                    txtYear.Clear();
                    Director selectedDirector = (Director)dgvDirectors.CurrentRow.DataBoundItem;
                    
                    // Remove from cache so that we can get a fresh batch
                    _cache.Remove($"movies_for_director_{selectedDirector.id}");
                    
                    dgvMovies.DataSource = selectedDirector.movies.ToList();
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

    private void btnPool_Click(object sender, EventArgs e)
    {
        IConfigurationRoot configuration = new ConfigurationBuilder()
            .SetBasePath(Directory.GetCurrentDirectory())
            .AddJsonFile("appsettings.json")
            .Build();

        string baseConnectionString = configuration.GetConnectionString("DefaultConnection");

        SqlConnectionStringBuilder pooledBuilder = new SqlConnectionStringBuilder(baseConnectionString);
        pooledBuilder.Pooling = true;
        string pooledConnString = pooledBuilder.ConnectionString;

        SqlConnectionStringBuilder unpooledBuilder = new SqlConnectionStringBuilder(baseConnectionString);
        unpooledBuilder.Pooling = false;
        string unpooledConnString = unpooledBuilder.ConnectionString;

        int iterations = 100;

        long unpooledTotalTime = MeasureConnectionTime(unpooledConnString, iterations);
        long pooledTotalTime = MeasureConnectionTime(pooledConnString, iterations);

        double unpooledAvg = (double)unpooledTotalTime / iterations;
        double pooledAvg = (double)pooledTotalTime / iterations;

        StringBuilder results = new StringBuilder();
        results.AppendLine($"Task A: CONNECTION POOLING ({iterations} iterations)\n");

        results.AppendLine("WITHOUT POOLING:");
        results.AppendLine($"- Total Time: {unpooledTotalTime} ms");
        results.AppendLine($"- Average Time: {unpooledAvg:F2} ms/connection\n");

        results.AppendLine("WITH POOLING:");
        results.AppendLine($"- Total Time: {pooledTotalTime} ms");
        results.AppendLine($"- Average Time: {pooledAvg:F2} ms/connection\n");

        MessageBox.Show(results.ToString(), "Task A Results", MessageBoxButtons.OK, MessageBoxIcon.Information);
    }

    private long MeasureConnectionTime(string connectionString, int iterations)
    {
        Stopwatch stopwatch = new Stopwatch();
        stopwatch.Start();

        for (int i = 0; i < iterations; ++i)
        {
            using (SqlConnection conn = new SqlConnection(connectionString))
            {
                conn.Open();
            }
        }

        stopwatch.Stop();
        return stopwatch.ElapsedMilliseconds;
    }


    private void btnLeak_Click(object sender, EventArgs e)
    {
        IConfigurationRoot configuration = new ConfigurationBuilder()
            .SetBasePath(Directory.GetCurrentDirectory())
            .AddJsonFile("appsettings.json")
            .Build();

        string baseConnectionString = configuration.GetConnectionString("DefaultConnection");

        // The default SQL timeout is 15 seconds
        // If we don't lower this, our app will freeze for 15 seconds waiting for a connection
        // We are lowering it to 2 seconds so it crashes faster
        SqlConnectionStringBuilder builder = new SqlConnectionStringBuilder(baseConnectionString);
        builder.ConnectTimeout = 2;
        string testConnString = builder.ConnectionString;

        StringBuilder result = new StringBuilder();
        result.AppendLine("Task B: CONNECTION LEAK SIMULATION\n");

        // The Problem
        result.AppendLine("SCENARIO 1: Opening 15 connections and never closing them...");

        // Keep them in list so garbage collector doesn't accidentally clean them up
        List<SqlConnection> leakedConnections = new List<SqlConnection>();

        try
        {
            for (int i = 1; i <= 15; ++i)
            {
                SqlConnection badConn = new SqlConnection(testConnString);
                badConn.Open();
                leakedConnections.Add(badConn);
            }
        }
        catch (Exception ex)
        {
            result.AppendLine($"\n POOL EXHAUSTED! Crashed at attempt #{leakedConnections.Count + 1}");
            result.AppendLine($"Error Message: {ex.Message}\n");
        }
        finally
        {
            foreach (SqlConnection conn in leakedConnections)
            {
                conn.Close();
            }
        }

        // The Fix
        result.AppendLine("SCENARIO 2: Using proper Resource Management...");
        int successfulConnections = 0;

        try
        {
            for (int i = 1; i <= 15; ++i)
            {
                using (SqlConnection goodConn = new SqlConnection(testConnString))
                {
                    goodConn.Open();
                    successfulConnections++;
                }
            }

            result.AppendLine($"Success! Open and safely closed {successfulConnections} connections without crashing");
        }
        catch (Exception ex)
        {
            result.AppendLine($"Error: {ex.Message}");
        }

        MessageBox.Show(result.ToString(), "Task B Results", MessageBoxButtons.OK, MessageBoxIcon.Information);
    }

    private void btnEagerLoad_Click(object sender, EventArgs e)
    {
        // Eager loading: We explicitly ask for the Movies alongside the Directors
        // This generates one big SQL query with an inner join
        var eagerLoadedDirectors = _db.Directors
            .Include(d => d.movies)
            .ToList();
    }

    private void btnCompareSQL_Click(object sender, EventArgs e)
    {
        int iterations = 100;

        IConfigurationRoot configuration = new ConfigurationBuilder()
            .SetBasePath(Directory.GetCurrentDirectory())
            .AddJsonFile("appsettings.json")
            .Build();

        string connString = configuration.GetConnectionString("DefaultConnection");

        Stopwatch stopwatch = new Stopwatch();

        // Native SQL
        stopwatch.Start();
        for (int i = 0; i < iterations; ++i)
        {
            using (SqlConnection conn = new SqlConnection(connString))
            {
                conn.Open();
                using (SqlCommand cmd = new SqlCommand("SELECT * FROM Movies", conn))
                {
                    using (SqlDataReader reader = cmd.ExecuteReader())
                    {
                        while (reader.Read())
                        {
                            string title = reader["title"].ToString();
                        }
                    }
                }
            }
        }

        stopwatch.Stop();
        long nativeTime = stopwatch.ElapsedMilliseconds;

        // ORM (Entity Framework Core)
        stopwatch.Restart();
        for (int i = 0; i < iterations; ++i)
        {
            using (AppDbContext context = new AppDbContext())
            {
                // .AsNoTracking makes read-only ORM queries faster because it tells EF Core not to waste memory tracking changes
                List<Movie> movies = context.Movies.AsNoTracking().ToList();
            }
        }
        
        stopwatch.Stop();
        long ormTime = stopwatch.ElapsedMilliseconds;

        double nativeAvg = (double)nativeTime / iterations;
        double ormAvg = (double)ormTime / iterations;

        StringBuilder results = new StringBuilder();
        results.AppendLine($"Native SQL vs ORM ({iterations} iterations)\n");
        
        results.AppendLine("NATIVE SQL:");
        results.AppendLine($"- Total Time: {nativeTime} ms");
        results.AppendLine($"- Average Time: {nativeAvg:F2} ms/query\n");
    
        results.AppendLine("ORM:");
        results.AppendLine($"- Total Time: {ormTime} ms");
        results.AppendLine($"- Average Time: {ormAvg:F2} ms/query\n");

        results.AppendLine("CONCLUSION:");
        results.AppendLine(
            "Native SQL is technically faster because it doesn't have the overhead mapping data to C# objects.");
        results.Append("However, ORM code is much shorter, cleaner and easier to maintain");

        MessageBox.Show(results.ToString(), "SQL vs ORM", MessageBoxButtons.OK, MessageBoxIcon.Information);
    }
}