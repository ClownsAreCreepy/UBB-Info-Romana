using Microsoft.EntityFrameworkCore.Storage;
using System.Diagnostics;
using Microsoft.Data.SqlClient;
using Microsoft.Extensions.Configuration;
using System.Text;
using EFCoreSecondLevelCacheInterceptor;
using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.Caching.Memory;
using Rezolvare.Database_Layer.Context;
using Rezolvare.Database_Layer.Model;

namespace Rezolvare.UI_Layer;

public partial class Form1 : Form
{
    private AppDbContext _db = new AppDbContext();

    // Caching
    private static IMemoryCache _cache = new MemoryCache(new MemoryCacheOptions());
    private int cacheHits = 0;
    private int cacheMisses = 0;

    // Pagination
    private int currentPage = 1;
    private int pageSize = 50;
    private int totalRecords = 0;
    private int totalPages = 0;

    private int firstIdOnPage = 0;
    private int lastIdOnPage = 0;


    public Form1()
    {
        InitializeComponent();

        // Make the columns stretch to fill the empty space
        dgvDirectors.AutoSizeColumnsMode = DataGridViewAutoSizeColumnsMode.Fill;
        dgvMovies.AutoSizeColumnsMode = DataGridViewAutoSizeColumnsMode.Fill;

        // SeedData();

        LoadDirectors();

        // Default Pagination
        togOffset.Checked = true;

        CheckDatabaseHealth();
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
                cacheMisses++;
                // Fetch from EF Core
                cachedDirectors = _db.Directors.ToList();

                // Setup rules for the cache (keep it in RAM for 5 minutes)
                MemoryCacheEntryOptions cacheOptions = new MemoryCacheEntryOptions()
                    .SetAbsoluteExpiration(TimeSpan.FromMinutes(5));

                // Save it to the cache for next time
                _cache.Set(cacheKey, cachedDirectors, cacheOptions);
            }
            else
            {
                cacheHits++;
            }

            UpdateCacheUi();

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
                    cacheMisses++;

                    // Fetch from EF Core
                    cachedMovies = selectedDirector.movies.ToList();

                    // Setup rules for the cache (keep it in RAM for 5 minutes)
                    MemoryCacheEntryOptions cacheOptions = new MemoryCacheEntryOptions()
                        .SetAbsoluteExpiration(TimeSpan.FromMinutes(5));

                    // Save it to the cache for next time
                    _cache.Set(cacheKey, cachedMovies, cacheOptions);
                }
                else
                {
                    cacheHits++;
                }

                UpdateCacheUi();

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


                totalRecords = 0;
                if (togOffset.Checked) LoadPageOffset();
                else if (togCursor.Checked) LoadPageCursor(true);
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

                    totalRecords = 0;
                    if (togOffset.Checked) LoadPageOffset();

                    txtTitle.Clear();
                    txtYear.Clear();
                    Director selectedDirector = (Director)dgvDirectors.CurrentRow.DataBoundItem;

                    // Remove from cache so that we can get a fresh batch
                    _cache.Remove($"movies_for_director_{selectedDirector.id}");

                    dgvMovies.DataSource = selectedDirector.movies.ToList();

                    totalRecords = 0;
                    if (togOffset.Checked) LoadPageOffset();
                    else if (togCursor.Checked) LoadPageCursor(true);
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

    // Lab 4:
    private void SeedData(int targetMovies = 10000, int targetDirectors = 50)
    {
        int currentDirectors = _db.Directors.Count();
        if (currentDirectors < targetDirectors)
        {
            int directorsToAdd = targetDirectors - currentDirectors;
            List<Director> newDirectors = new List<Director>();

            for (int i = 0; i < directorsToAdd; ++i)
            {
                newDirectors.Add(new Director()
                {
                    nume = $"Director {Guid.NewGuid().ToString().Substring(0, 6)}"
                });
            }

            _db.Directors.AddRange(newDirectors);
            _db.SaveChanges();
        }

        int currentMovies = _db.Movies.Count();
        if (currentMovies < targetMovies)
        {
            int moviesToAdd = targetMovies - currentMovies;
            List<Movie> newMovies = new List<Movie>();
            Random rnd = new Random();

            List<int> directorIds = _db.Directors.Select(d => d.id).ToList();

            for (int i = 0; i < moviesToAdd; ++i)
            {
                newMovies.Add(new Movie
                {
                    title = $"Project {Guid.NewGuid().ToString().Substring(0, 8)}",
                    release_year = rnd.Next(1970, 2026),
                    id_director = directorIds[rnd.Next(directorIds.Count)]
                });
            }

            _db.Movies.AddRange(newMovies);
            _db.SaveChanges();
        }
    }

    private void btnNPlusOne_Click(object sender, EventArgs e)
    {
        StringBuilder results = new StringBuilder();
        results.AppendLine("Task 1: The N+1 Query Problem\n");

        // Bad Method
        long badTime = 0;
        int directorCount = 0;

        using (AppDbContext badContext = new AppDbContext())
        {
            Stopwatch sw = Stopwatch.StartNew();

            // Query 1: Fetch all directors
            List<Director> directors = badContext.Directors.ToList();
            directorCount = directors.Count;

            // Queries 2 to N + 1: Lazy loading triggers a new DB trip for every director
            foreach (Director d in directors)
            {
                int movieCount = d.movies.Count;
            }

            sw.Stop();
            badTime = sw.ElapsedMilliseconds;
        }

        results.AppendLine("THE BAD WAY (Lazy Loading):");
        results.AppendLine($"- Total Time: {badTime} ms");
        results.AppendLine(
            $"- Queries Executed: 1 (for Directors) + {directorCount} (for Movies) = {1 + directorCount} total queries\n\n");

        // Good Method
        long goodTime = 0;

        using (AppDbContext goodContext = new AppDbContext())
        {
            Stopwatch sw = Stopwatch.StartNew();

            // Query 1: Fetch directors AND their movies with a join
            List<Director> directors = goodContext.Directors.AsNoTracking().Include(d => d.movies).ToList();

            // Because of .Include(), the movies are now in RAM
            foreach (Director d in directors)
            {
                int movieCount = d.movies.Count;
            }

            sw.Stop();
            goodTime = sw.ElapsedMilliseconds;
        }

        results.AppendLine("THE GOOD WAY (Eager Loading):");
        results.AppendLine($"- Total Time: {goodTime} ms");
        results.AppendLine($"- Queries Executed: 1 (for Directors + Movies)\n\n");

        results.AppendLine("CONCLUSION:");
        results.AppendLine(
            $"Eager loading was {badTime - goodTime} ms faster by avoiding {directorCount} unnecessary database trips");

        MessageBox.Show(results.ToString(), "N+1 Problem", MessageBoxButtons.OK, MessageBoxIcon.Information);
    }

    private void btnTestIndexes_Click(object sender, EventArgs e)
    {
        int iterations = 100;
        long timeExact, timeFk, timeRange, timeMulti;

        string testTitle = "Barbie";
        int testDirectorId = 2;

        using (AppDbContext context = new AppDbContext())
        {
            // Title
            Stopwatch sw = Stopwatch.StartNew();
            for (int i = 0; i < iterations; ++i)
            {
                List<Movie> movies = context.Movies.AsNoTracking().Where(m => m.title == testTitle)
                    .Cacheable(CacheExpirationMode.Absolute, TimeSpan.FromMinutes(5)).ToList();
            }

            sw.Stop();
            timeExact = sw.ElapsedMilliseconds;

            // Foreign Key
            sw.Restart();
            for (int i = 0; i < iterations; ++i)
            {
                List<Movie> movies = context.Movies.AsNoTracking().Where(m => m.id_director == testDirectorId).ToList();
            }

            sw.Stop();
            timeFk = sw.ElapsedMilliseconds;

            // Range
            sw.Restart();
            for (int i = 0; i < iterations; ++i)
            {
                List<Movie> movies = context.Movies.AsNoTracking()
                    .Where(m => m.release_year >= 2000 && m.release_year <= 2010).ToList();
            }

            sw.Stop();
            timeRange = sw.ElapsedMilliseconds;

            // Multi-Column
            sw.Restart();
            for (int i = 0; i < iterations; ++i)
            {
                List<Movie> movies = context.Movies.AsNoTracking()
                    .Where(m => m.id_director == testDirectorId && m.release_year > 2000).ToList();
            }

            sw.Stop();
            timeMulti = sw.ElapsedMilliseconds;
        }

        StringBuilder results = new StringBuilder();
        results.AppendLine($"Task 2: Index Performance ({iterations} iterations each)\n");
        results.AppendLine($"1. Exact Match (Title): {timeExact} ms");
        results.AppendLine($"2. Foreign Key (Director): {timeFk} ms");
        results.AppendLine($"3. Range (Year 2000-2010): {timeRange} ms");
        results.AppendLine($"4. Multi-Column (Director + Year > 2000): {timeMulti} ms");

        MessageBox.Show(results.ToString(), "Benchmark Results", MessageBoxButtons.OK, MessageBoxIcon.Information);
    }

    private void LoadPageOffset()
    {
        try
        {
            using (AppDbContext context = new AppDbContext())
            {
                // Total count
                if (totalRecords == 0)
                {
                    totalRecords = context.Movies.Count();
                }

                totalPages = (int)Math.Ceiling((double)totalRecords / pageSize);

                // How many rows to skip
                int offset = (currentPage - 1) * pageSize;

                // Fetch the specific page
                List<Movie> pagedMovies = context.Movies.AsNoTracking()
                    .OrderBy(m => m.id)
                    .Skip(offset)
                    .Take(pageSize)
                    .ToList();

                dgvMovies.DataSource = pagedMovies;

                if (pagedMovies.Any())
                {
                    firstIdOnPage = pagedMovies.First().id;
                    lastIdOnPage = pagedMovies.Last().id;
                }

                UpdatePaginationUi();
            }
        }
        catch (Exception ex)
        {
            MessageBox.Show("Error loading page: " + ex.Message);
        }
    }

    private void LoadPageCursor(bool goingForward)
    {
        try
        {
            using (AppDbContext context = new AppDbContext())
            {
                if (totalRecords == 0)
                {
                    totalRecords = context.Movies.Count();
                }

                totalPages = (int)Math.Ceiling((double)totalRecords / pageSize);

                List<Movie> pagedMovies = new List<Movie>();

                // If on page 1, load the first x records normally
                if (currentPage == 1)
                {
                    pagedMovies = context.Movies.AsNoTracking()
                        .OrderBy(m => m.id)
                        .Take(pageSize)
                        .ToList();
                } // If going next, grab records where id > the last one we saw 
                else if (goingForward)
                {
                    pagedMovies = context.Movies.AsNoTracking()
                        .Where(m => m.id > lastIdOnPage)
                        .OrderBy(m => m.id)
                        .Take(pageSize)
                        .ToList();
                } // If going back, grab records where id < the first one we saw, sort backwards, then flip it
                else
                {
                    pagedMovies = context.Movies.AsNoTracking()
                        .Where(m => m.id < firstIdOnPage)
                        .OrderByDescending(m => m.id)
                        .Take(pageSize)
                        .ToList();

                    pagedMovies.Reverse(); // flip them back to normal order for the ui
                }

                dgvMovies.DataSource = pagedMovies;

                if (pagedMovies.Any())
                {
                    firstIdOnPage = pagedMovies.First().id;
                    lastIdOnPage = pagedMovies.Last().id;
                }

                UpdatePaginationUi();
            }
        }
        catch (Exception ex)
        {
            MessageBox.Show("Error loading page: " + ex.Message);
        }
    }

    private void UpdatePaginationUi()
    {
        lblPageInfo.Text = $"Page {currentPage} of {totalPages}";
        lblTotal.Text = $"Total Movies: {totalRecords:N0}";

        btnPrev.Enabled = currentPage > 1;
        btnNext.Enabled = currentPage < totalPages;
    }

    private void btnNext_Click(object sender, EventArgs e)
    {
        if (currentPage < totalPages)
        {
            currentPage++;

            if (togOffset.Checked) LoadPageOffset();
            else if (togCursor.Checked) LoadPageCursor(true);
        }
    }

    private void btnPrev_Click(object sender, EventArgs e)
    {
        if (currentPage > 1)
        {
            currentPage--;

            if (togOffset.Checked) LoadPageOffset();
            else if (togCursor.Checked) LoadPageCursor(false);
        }
    }

    private void cmbPageSize_SelectedIndexChanged(object sender, EventArgs e)
    {
        if (int.TryParse(cmbPageSize.Text, out int newSize))
        {
            pageSize = newSize;
            currentPage = 1;

            if (togOffset.Checked) LoadPageOffset();
            else if (togCursor.Checked) LoadPageCursor(true);
        }
    }

    private void btnTestPagination_Click(object sender, EventArgs e)
    {
        int testPageSize = 50;
        long offsetMidTime, offsetLastTime;
        long cursorMidTime, cursorLastTime;

        using (AppDbContext context = new AppDbContext())
        {
            int total = context.Movies.Count();
            int lastPage = (int)Math.Ceiling((double)total / testPageSize);
            int middlePage = lastPage / 2;

            // Offset
            Stopwatch sw = Stopwatch.StartNew();

            // Jump to middle page
            List<Movie> offsetMid = context.Movies.AsNoTracking().OrderBy(m => m.id)
                .Skip((middlePage - 1) * testPageSize)
                .Take(testPageSize).ToList();
            sw.Stop();
            offsetMidTime = sw.ElapsedMilliseconds;

            // Jump to last page
            sw.Restart();
            List<Movie> offsetLast = context.Movies.AsNoTracking().OrderBy(m => m.id)
                .Skip((lastPage - 1) * testPageSize)
                .Take(testPageSize).ToList();
            sw.Stop();
            offsetLastTime = sw.ElapsedMilliseconds;

            // Cursor
            int middlePivotId = context.Movies.OrderBy(m => m.id).Skip((middlePage - 1) * testPageSize)
                .Select(m => m.id).FirstOrDefault();
            int lastPivotId = context.Movies.OrderBy(m => m.id).Skip((lastPage - 1) * testPageSize)
                .Select(m => m.id).FirstOrDefault();

            // Jump to middle page
            sw.Restart();
            List<Movie> cursorMid = context.Movies.AsNoTracking().Where(m => m.id >= middlePivotId).OrderBy(m => m.id)
                .Take(testPageSize).ToList();
            sw.Stop();
            cursorMidTime = sw.ElapsedMilliseconds;


            // Jump to last page
            sw.Restart();
            List<Movie> cursorLast = context.Movies.AsNoTracking().Where(m => m.id >= lastPivotId).OrderBy(m => m.id)
                .Take(testPageSize).ToList();
            sw.Stop();
            cursorLastTime = sw.ElapsedMilliseconds;
        }

        StringBuilder results = new StringBuilder();
        results.AppendLine("Task 3: Pagination Benchmark (10,000+ rows)\n");

        results.AppendLine("STRATEGY 1: OFFSET (.Skip.Take)");
        results.AppendLine($"- Fetching Middle Page: {offsetMidTime} ms");
        results.AppendLine($"- Fetching Last Page: {offsetLastTime} ms");

        results.AppendLine("STRATEGY 2: CURSOR (WHERE id > X)");
        results.AppendLine($"- Fetching Middle Page: {cursorMidTime} ms");
        results.AppendLine($"- Fetching Last Page: {cursorLastTime} ms");

        MessageBox.Show(results.ToString(), "Pagination Test Results", MessageBoxButtons.OK,
            MessageBoxIcon.Information);
    }

    private void UpdateCacheUi()
    {
        lblCacheHits.Text = $"Cache Hits: {cacheHits}";
        lblCacheMisses.Text = $"Cache Misses: {cacheMisses}";
    }

    private void btnTestCache_Click(object sender, EventArgs e)
    {
        if (dgvDirectors.CurrentRow == null)
        {
            MessageBox.Show("Please select a director first to test the cache!");
            return;
        }

        Director selectedDirector = (Director)dgvDirectors.CurrentRow.DataBoundItem;
        string cacheKey = $"movies_for_director_{selectedDirector.id}";

        _cache.Remove(cacheKey);

        long missTime = 0;
        long hitTime = 0;

        // Cache miss
        Stopwatch sw = Stopwatch.StartNew();
        if (!_cache.TryGetValue(cacheKey, out List<Movie> firstLoad))
        {
            using (AppDbContext context = new AppDbContext())
            {
                firstLoad = context.Movies.AsNoTracking().Where(m => m.id == selectedDirector.id).ToList();
            }

            _cache.Set(cacheKey, firstLoad,
                new MemoryCacheEntryOptions().SetAbsoluteExpiration(TimeSpan.FromMinutes(5)));
        }

        sw.Stop();
        missTime = sw.ElapsedMilliseconds;

        // Cache hit
        sw.Restart();
        if (_cache.TryGetValue(cacheKey, out List<Movie> secondLoad))
        {
        }

        sw.Stop();
        hitTime = sw.ElapsedMilliseconds;

        StringBuilder results = new StringBuilder();
        results.AppendLine("TASK 4: Cache Performance Benchmark\n");

        results.AppendLine("1. First Load (Cache Miss):");
        results.AppendLine("- Required full database query");
        results.AppendLine($"- Time taken: {missTime} ms\n");

        results.AppendLine("2. Second Load (Cache Hit):");
        results.AppendLine("- Retrieved instantly from RAM");
        results.AppendLine($"- Time taken: {hitTime} ms\n");

        results.AppendLine("CONCLUSION:");
        results.AppendLine($"Caching improved performance by {missTime - hitTime} ms for this specific query");

        MessageBox.Show(results.ToString(), "Cache Benchmark Results", MessageBoxButtons.OK,
            MessageBoxIcon.Information);
    }

    private void btnTestBulkOps_Click(object sender, EventArgs e)
    {
        if (dgvDirectors.CurrentRow == null)
        {
            MessageBox.Show("Please select a director first so we know whose movies to update!");
            return;
        }

        Director selectedDirector = (Director)dgvDirectors.CurrentRow.DataBoundItem;
        long individualTime, batchTime, bulkTime;

        try
        {
            // Individual Updates
            using (AppDbContext context = new AppDbContext())
            {
                List<Movie> movies = context.Movies.Where(m => m.id_director == selectedDirector.id).ToList();

                Stopwatch sw = Stopwatch.StartNew();
                foreach (Movie m in movies)
                {
                    m.release_year += 1;
                    context.SaveChanges(); // big no-no
                }

                sw.Stop();
                individualTime = sw.ElapsedMilliseconds;
            }

            // Batching
            using (AppDbContext context = new AppDbContext())
            {
                List<Movie> movies = context.Movies.Where(m => m.id_director == selectedDirector.id).ToList();

                Stopwatch sw = Stopwatch.StartNew();
                int count = 0;
                foreach (Movie m in movies)
                {
                    m.release_year += 1;
                    count++;

                    if (count % 50 == 0)
                    {
                        context.SaveChanges();
                    }
                }

                context.SaveChanges();
                sw.Stop();
                batchTime = sw.ElapsedMilliseconds;
            }

            // Bulking
            using (AppDbContext context = new AppDbContext())
            {
                Stopwatch sw = Stopwatch.StartNew();

                // Update movies directly in the database
                context.Movies
                    .Where(m => m.id_director == selectedDirector.id)
                    .ExecuteUpdate(s => s.SetProperty(m => m.release_year, m => m.release_year + 1));

                sw.Stop();
                bulkTime = sw.ElapsedMilliseconds;
            }

            _cache.Remove($"movies_for_director_{selectedDirector.id}");
            if (togOffset.Checked) LoadPageOffset();
            else if (togCursor.Checked) LoadPageCursor(true);

            StringBuilder results = new StringBuilder();
            results.AppendLine($"Task 5: Bulk Update (Updating ~200 movies)\n");

            results.AppendLine($"1. INDIVIDUAL (SaveChanges in loop): {individualTime} ms");
            results.AppendLine($"2. BATCHING (SaveChanges every 50): {batchTime} ms");
            results.AppendLine($"3. BULK (.ExecuteUpdate): {bulkTime} ms\n");

            results.AppendLine("CONCLUSION:");
            results.AppendLine("-Individual: Worst performance (Network Bottleneck)");
            results.AppendLine("-Batching: Good balance for massive data processing in C# memory");
            results.AppendLine("-Bulk: Fastest performance (Bypasses C# completely and updates purely in SQL)");

            MessageBox.Show(results.ToString(), "Bulk Operations Results", MessageBoxButtons.OK,
                MessageBoxIcon.Information);
        }
        catch (Exception ex)
        {
            MessageBox.Show("Error during bulk operations: " + ex.Message);
        }
    }

    private void btnTestPrepared_Click(object sender, EventArgs e)
    {
        int iterations = 1000;
        long unpreparedTime = 0;
        long preparedTime = 0;

        IConfigurationRoot configuration = new ConfigurationBuilder()
            .SetBasePath(Directory.GetCurrentDirectory())
            .AddJsonFile("appsettings.json")
            .Build();

        string connString = configuration.GetConnectionString("DefaultConnection");

        try
        {
            // Unprepared
            Stopwatch sw = Stopwatch.StartNew();
            using (SqlConnection conn = new SqlConnection(connString))
            {
                conn.Open();
                for (int i = 1; i <= iterations; ++i)
                {
                    using (SqlCommand cmd = new SqlCommand("SELECT id, title FROM Movies WHERE id = @id", conn))
                    {
                        cmd.Parameters.AddWithValue("@id", 1);

                        using (SqlDataReader reader = cmd.ExecuteReader())
                        {
                            if (reader.Read())
                            {
                            }
                        }
                    }
                }
            }

            sw.Stop();
            unpreparedTime = sw.ElapsedMilliseconds;

            // Prepared
            sw.Restart();
            using (SqlConnection conn = new SqlConnection(connString))
            {
                conn.Open();

                using (SqlCommand cmd = new SqlCommand("SELECT id, title FROM Movies WHERE id = @id", conn))
                {
                    cmd.Parameters.Add("@id", System.Data.SqlDbType.Int);

                    // Tell SQL to compile and cache the plan right now
                    cmd.Prepare();

                    for (int i = 1; i <= iterations; ++i)
                    {
                        cmd.Parameters["@id"].Value = 1;

                        using (SqlDataReader reader = cmd.ExecuteReader())
                        {
                            if (reader.Read())
                            {
                            }
                        }
                    }
                }
            }

            sw.Stop();
            preparedTime = sw.ElapsedMilliseconds;

            StringBuilder results = new StringBuilder();
            results.AppendLine($"Task 6: Prepared Statements ({iterations} queries)\n");

            results.AppendLine($"1. UNPREPARED (New command each time): {unpreparedTime} ms\n");
            results.AppendLine($"2. PREPARED (cmd.Prepare()): {preparedTime} ms");

            MessageBox.Show(results.ToString(), "Prepared Statement Results", MessageBoxButtons.OK,
                MessageBoxIcon.Information);
        }
        catch (Exception ex)
        {
            MessageBox.Show("Error during prepared statement testing: " + ex.Message);
        }
    }

    private async void CheckDatabaseHealth()
    {
        try
        {
            // await keyword sends this to a background thread
            bool isOnline = await _db.Database.CanConnectAsync();

            if (isOnline)
            {
                lblDbStatus.Text = "DB: Online (Healthy)";
                lblDbStatus.ForeColor = Color.Green;
            }
            else
            {
                lblDbStatus.Text = "DB: Offline (Unreachable)";
                lblDbStatus.ForeColor = Color.Red;
            }
        }
        catch
        {
            lblDbStatus.Text = "DB: Offline (Error)";
            lblDbStatus.ForeColor = Color.Red;
        }
    }

    private void tmrHealthCheck_Tick(object sender, EventArgs e)
    {
        CheckDatabaseHealth();
    }

    private async void btnRunAllTests_Click(object sender, EventArgs e)
    {
        if (dgvDirectors.CurrentRow == null)
        {
            MessageBox.Show("Please select a director first!");
            return;
        }

        Director selectedDirector = (Director)dgvDirectors.CurrentRow.DataBoundItem;

        btnRunAllTests.Enabled = false;
        string originalText = btnRunAllTests.Text;
        btnRunAllTests.Text = "Testing...";

        await Task.Run(() =>
        {
            StringBuilder report = new StringBuilder();
            report.AppendLine("==============================================");
            report.AppendLine("     AUTOMATED TEST REPORT       ");
            report.AppendLine($"    Generated: {DateTime.Now}   ");
            report.AppendLine("==============================================");

            try
            {
                // N + 1
                report.AppendLine("TASK 1: N + 1 QUERY PROBLEM");
                long badTime, goodTime;
                using (AppDbContext badContext = new AppDbContext())
                {
                    Stopwatch sw = Stopwatch.StartNew();

                    List<Director> directors = badContext.Directors.ToList();

                    foreach (Director d in directors)
                    {
                        int c = d.movies.Count;
                    }

                    sw.Stop();
                    badTime = sw.ElapsedMilliseconds;
                }

                using (AppDbContext goodContext = new AppDbContext())
                {
                    Stopwatch sw = Stopwatch.StartNew();

                    List<Director> directors = goodContext.Directors.AsNoTracking().Include(d => d.movies).ToList();

                    foreach (Director d in directors)
                    {
                        int c = d.movies.Count;
                    }

                    sw.Stop();
                    goodTime = sw.ElapsedMilliseconds;
                }

                report.AppendLine($"- Lazy Loading (Bad): {badTime} ms");
                report.AppendLine($"- Eager Loading (Good): {goodTime} ms\n");

                // Index
                report.AppendLine("TASK 2: INDEX PERFORMANCE (100 Iterations)");
                using (var ctx = new AppDbContext())
                {
                    Stopwatch sw = Stopwatch.StartNew();

                    for (int i = 0; i < 100; i++) 
                        ctx.Movies.AsNoTracking().Where(m => m.title == "Barbie").ToList();

                    sw.Stop();
                    report.AppendLine($"- Exact Match: {sw.ElapsedMilliseconds} ms");

                    sw.Restart();
                    for (int i = 0; i < 100; i++)
                        ctx.Movies.AsNoTracking().Where(m => m.id_director == selectedDirector.id).ToList();

                    sw.Stop();
                    report.AppendLine($"- Foreign Key: {sw.ElapsedMilliseconds} ms\n");
                }
                
                // Pagination
                report.AppendLine("TASK 3: PAGINATION STRATEGIES");
                using (var ctx = new AppDbContext())
                {
                    int total = ctx.Movies.Count();
                    int lastPage = (int)Math.Ceiling((double)total / 50);

                    Stopwatch sw = Stopwatch.StartNew();
                    
                    ctx.Movies.AsNoTracking().OrderBy(m => m.id).Skip((lastPage - 1) * 50).Take(50).ToList();
                    
                    sw.Stop();
                    report.AppendLine($"- Offset (Last Page): {sw.ElapsedMilliseconds} ms");

                    
                    int lastId = ctx.Movies.OrderBy(m => m.id).Skip((lastPage - 1) * 50).Select(m => m.id)
                        .FirstOrDefault();
                    sw.Restart();
                    
                    ctx.Movies.AsNoTracking().Where(m => m.id >= lastId).OrderBy(m => m.id).Take(50).ToList();
                    
                    sw.Stop();
                    report.AppendLine($"- Cursor (Last Page): {sw.ElapsedMilliseconds} ms\n");
                }

                // Bulk operations
                report.AppendLine("TASK 5: BULK OPERATIONS (~200 records)");
                using (var ctx = new AppDbContext())
                {
                    var movies = ctx.Movies.Where(m => m.id_director == selectedDirector.id).ToList();
                    Stopwatch sw = Stopwatch.StartNew();
                    foreach (var m in movies)
                    {
                        m.release_year += 1;
                        ctx.SaveChanges();
                    }

                    sw.Stop();
                    report.AppendLine($"- Individual Saves: {sw.ElapsedMilliseconds} ms");

                    sw.Restart();
                    ctx.Movies.Where(m => m.id_director == selectedDirector.id)
                        .ExecuteUpdate(s => s.SetProperty(m => m.release_year, m => m.release_year + 1));
                    
                    sw.Stop();
                    report.AppendLine($"- .ExecuteUpdate (Bulk): {sw.ElapsedMilliseconds} ms\n");
                }

                // Save to file
                string desktopPath = Environment.GetFolderPath(Environment.SpecialFolder.Desktop);
                string filePath = Path.Combine(desktopPath, "All_Tests_Report.txt");
                
                File.AppendAllText(filePath, report.ToString());

                Process.Start(new ProcessStartInfo
                {
                    FileName = filePath,
                    UseShellExecute = true
                });
            }
            catch (Exception ex)
            {
                MessageBox.Show("Error running tests: " + ex.Message);
            }
        });

        btnRunAllTests.Text = originalText;
        btnRunAllTests.Enabled = true;
    }
}