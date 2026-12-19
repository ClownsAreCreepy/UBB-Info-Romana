namespace Rezolvare;
using System.Data;
using System.Diagnostics;
using System.Windows.Forms.DataVisualization.Charting;
using Microsoft.Data.SqlClient;

public partial class Form1 : Form
{
    private Chart _chartPerformance;

    private readonly string _connString =
        @"Data Source=DESKTOP-7RIAS4M\SQLEXPRESS;Initial Catalog=Management;Integrated Security=True;TrustServerCertificate=True;";
    public Form1()
    {
        InitializeComponent();
        // Make the columns stretch to fill the empty space
        dgvEmployees.AutoSizeColumnsMode = DataGridViewAutoSizeColumnsMode.Fill;
        
        SetupBonusChart();
        RefreshGrid();
    }
    
    // Helper to safely write from any thread
    private void Log(string message)
    {
        if (rtbLog.InvokeRequired)
            rtbLog.Invoke(() => rtbLog.AppendText(message + Environment.NewLine));
        else
            rtbLog.AppendText(message + Environment.NewLine);
    }

    private void DisableButtons()
    {
        btnDirtyRead.Enabled = false;
        btnNonRepeatable.Enabled = false;
        btnPhantomRead.Enabled = false;
        btnLostUpdate.Enabled = false;
        btnDeadlock.Enabled = false;
        btnBatchTest.Enabled = false;
    }
    
    private void EnableButtons()
    {
        btnDirtyRead.Enabled = true;
        btnNonRepeatable.Enabled = true;
        btnPhantomRead.Enabled = true;
        btnLostUpdate.Enabled = true;
        btnDeadlock.Enabled = true;
        btnBatchTest.Enabled = true;
    }

    private void CleanupBatchData()
    {
        using (SqlConnection conn = new SqlConnection(_connString))
        {
            conn.Open();
            using (SqlCommand cmd = new SqlCommand("DELETE FROM employees WHERE name LIKE 'BatchEmployee%'", conn))
            {
                cmd.ExecuteNonQuery();
            }
        }
    }
    
    private void RefreshGrid()
    {
        if (dgvEmployees.InvokeRequired)
        {
            dgvEmployees.Invoke(RefreshGrid);
            return;
        }

        using (SqlConnection conn = new SqlConnection(_connString))
        {
            SqlDataAdapter adapter = new SqlDataAdapter("SELECT * FROM employees", conn);
            DataTable dt = new DataTable();
            adapter.Fill(dt);
            dgvEmployees.DataSource = dt;
        }
    }

    private void SetupBonusChart()
    {
        _chartPerformance = new Chart();

        _chartPerformance.Size = new Size(464, 360);
        _chartPerformance.Location = new Point(575, 380);

        // Keep the chart in the bottom right even when resizing
        _chartPerformance.Anchor = AnchorStyles.Bottom | AnchorStyles.Right;
        
        // Set up the visual area
        ChartArea chartArea = new ChartArea("MainArea");
        _chartPerformance.ChartAreas.Add(chartArea);

        // Set up the bars on the graph
        Series series = new Series("Execution Time (ms)");
        series.ChartType = SeriesChartType.Column;
        series.IsValueShownAsLabel = true;
        _chartPerformance.Series.Add(series);
        
        // Add it to the form
        Controls.Add(_chartPerformance);
    }
    
    // DIRTY READ
    private async Task RunDirtyRead(IsolationLevel isolationForUserB)
    {
        Log($"--- STARTING DIRTY READ TEST (User B Isolation: {isolationForUserB}) ---");
        
        // Task A: User makes a mistake and rolls back
        Task taskA = Task.Run(() =>
        {
            using (SqlConnection conn = new SqlConnection(_connString))
            {
                conn.Open();
                using (SqlTransaction tran = conn.BeginTransaction(IsolationLevel.ReadCommitted))
                using (SqlCommand cmd = conn.CreateCommand())
                {
                    cmd.Transaction = tran;
                    try
                    {
                        Log("User A: BEGIN TRANSACTION");
                        cmd.CommandText = "UPDATE employees SET salary = 10000 WHERE id = 1";
                        cmd.ExecuteNonQuery();
                        Log("User A: Salary updated to 10000 (uncommited). Waiting 3 seconds...");

                        Thread.Sleep(3000);

                        tran.Rollback();
                        Log("User A: Made a mistake! ROLLBACK executed");
                    }
                    catch (Exception ex)
                    {
                        tran.Rollback();
                        Log("User A error: " + ex.Message);
                    }
                }
            }
        });

        // Task B: User who tries to read the data at the same time
        Task taskB = Task.Run(() =>
        {
            // Wait so A makes the update
            Thread.Sleep(1000);

            using (SqlConnection conn = new SqlConnection(_connString))
            {
                conn.Open();
                
                using (SqlTransaction tran = conn.BeginTransaction(isolationForUserB))
                using (SqlCommand cmd = conn.CreateCommand())
                {
                    cmd.Transaction = tran;
                    try
                    {
                        Log($"User B: Begin TRANSACTION ({isolationForUserB})");
                        cmd.CommandText = "SELECT salary FROM employees WHERE id = 1";

                        object result = cmd.ExecuteScalar();
                        Log($"User B: Read salary: {result}");

                        tran.Commit();
                    }
                    catch (Exception ex)
                    {
                        tran.Rollback();
                        Log($"User B error: " + ex.Message);
                    }
                }
            }
        });

        await Task.WhenAll(taskA, taskB);
        Log("--- TEST FINISHED ---\n");
        RefreshGrid();
    }


    private async void btnDirtyRead_Click(object sender, EventArgs e)
    {
        // Make it non-spammable
        DisableButtons();
        rtbLog.Clear();
        
        // Problem: Read Uncommitted allows dirty reads
        await RunDirtyRead(IsolationLevel.ReadUncommitted);
        
        Log("Waiting 2 seconds before running the fix...\n");
        await Task.Delay(2000);

        // Fix: Read Commited blocks dirty reads until User A finishes
        await RunDirtyRead(IsolationLevel.ReadCommitted);

        EnableButtons();
    }
    
    // NON-REPEATABLE READ
    private async Task RunNonRepeatableRead(IsolationLevel isolationForUserA)
    {
        Log($"--- STARTING NON-REPEATABLE READ TEST (User A isolation: {isolationForUserA}) ---");

        // Task A: User reads the data twice
        Task taskA = Task.Run(() =>
        {
            using (SqlConnection conn = new SqlConnection(_connString))
            {
                conn.Open();
                using (SqlTransaction tran = conn.BeginTransaction(isolationForUserA))
                using (SqlCommand cmd = conn.CreateCommand())
                {
                    cmd.Transaction = tran;
                    try
                    {
                        Log($"User A: BEGIN TRANSACTION ({isolationForUserA})");
                        cmd.CommandText = "SELECT salary FROM employees WHERE id = 1";

                        object result = cmd.ExecuteScalar();
                        Log($"User A: First read, salary is {result}");
                        
                        Log("User A: Waiting 3 seconds before reading again...");
                        Thread.Sleep(3000);

                        result = cmd.ExecuteScalar();
                        Log($"User A: Second read, salary is {result}");
                        
                        tran.Commit();
                    }
                    catch (Exception ex)
                    {
                        tran.Rollback();
                        Log("User A error: " + ex.Message);
                    }
                }
            }
        });
        
        // Task B: User sneaks in and updates the salary
        Task taskB = Task.Run(() =>
        {
            Thread.Sleep(1000);
            using (SqlConnection conn = new SqlConnection(_connString))
            {
                conn.Open();
                using (SqlTransaction tran = conn.BeginTransaction(IsolationLevel.ReadCommitted))
                using (SqlCommand cmd = conn.CreateCommand())
                {
                    cmd.Transaction = tran;
                    try
                    {
                        Log("User B: BEGIN TRANSACTION");
                        cmd.CommandText = "UPDATE employees SET salary = salary + 1000 WHERE id = 1";
                        cmd.ExecuteNonQuery();

                        tran.Commit();
                        Log("User B: Updated salary and committed");
                    }
                    catch (Exception ex)
                    {
                        tran.Rollback();
                        Log("User B error: " + ex.Message);
                    }
                }
            }
        });

        await Task.WhenAll(taskA, taskB);
        Log("--- TEST FINISHED ---\n");
        RefreshGrid();
    }

    private async void btnNonRepeatable_Click(object sender, EventArgs e)
    {
        DisableButtons();
        rtbLog.Clear();
        
        // Problem: Read Committed only locks row during the read
        // It lets go immediately afterward tho
        await RunNonRepeatableRead(IsolationLevel.ReadCommitted);

        Log("Waiting 2 seconds before running the fix...\n");
        await Task.Delay(2000);

        // Fix: Repeatable Read places a Shared Lock on the row and holds it until the end of the transaction
        // User B will literally be frozen trying to update it until User A completely finishes
        await RunNonRepeatableRead(IsolationLevel.RepeatableRead);

        EnableButtons();
    }
    
    // PHANTOM READ
    private async Task RunPhantomRead(IsolationLevel isolationForUserA)
    {
        Log($"--- STARTING PHANTOM READ TEST (User A isolation: {isolationForUserA}) ---");

        Task taskA = Task.Run(() =>
        {
            using (SqlConnection conn = new SqlConnection(_connString))
            {
                conn.Open();
                using (SqlTransaction tran = conn.BeginTransaction(isolationForUserA))
                using (SqlCommand cmd = conn.CreateCommand())
                {
                    cmd.Transaction = tran;
                    try
                    {
                        Log($"User A: BEGIN TRANSACTION ({isolationForUserA})");
                        cmd.CommandText = "SELECT COUNT(*) FROM employees WHERE department_id = 3";

                        int count = (int)cmd.ExecuteScalar();
                        Log($"User A: First count, we got {count} employees");

                        Log($"Waiting 3 seconds before counting again...");
                        Thread.Sleep(3000);

                        count = (int)cmd.ExecuteScalar();
                        Log($"User A: Second count, we got {count} employees");

                        tran.Commit();
                    }
                    catch (Exception ex)
                    {
                        tran.Rollback();
                        Log("User A error: " + ex.Message);
                    }
                }
            }
        });

        Task taskB = Task.Run(() =>
        {
            Thread.Sleep(1000);

            using (SqlConnection conn = new SqlConnection(_connString))
            {
                conn.Open();
                using (SqlTransaction tran = conn.BeginTransaction(IsolationLevel.ReadCommitted))
                using (SqlCommand cmd = conn.CreateCommand())
                {
                    cmd.Transaction = tran;
                    try
                    {
                        Log("User B: BEGIN TRANSACTION");
                        cmd.CommandText =
                            "INSERT INTO employees (name, department_id, salary) VALUES ('New Guy', 3, 400.00)";
                        cmd.ExecuteNonQuery();

                        tran.Commit();
                        Log("User B: Inserted new employee and committed");
                    }
                    catch (Exception ex)
                    {
                        tran.Rollback();
                        Log("User B error: " + ex.Message);
                    }
                }
            }
        });

        await Task.WhenAll(taskA, taskB);
        Log("--- TEST FINISHED ---\n");
        RefreshGrid();
    }

    private async void btnPhantomRead_Click(object sender, EventArgs e)
    {
        DisableButtons();
        rtbLog.Clear();

        // Problem: Repeatable Read only locks existing rows (it allows phantoms)
        await RunPhantomRead(IsolationLevel.RepeatableRead);
        
        Log("Waiting 2 seconds before running the fix...\n");
        await Task.Delay(2000);

        // Fix: Serializable locks the entire range/table
        await RunPhantomRead(IsolationLevel.Serializable);
        
        RefreshGrid();
        EnableButtons();
    }

    private async Task RunLostUpdate(IsolationLevel isolationLevel)
    {
        Log($"--- STARTING LOST UPDATE TEST (Isolation: {isolationLevel}) ---");

        Task taskA = Task.Run(() =>
        {
            using (SqlConnection conn = new SqlConnection(_connString))
            {
                conn.Open();
                using (SqlTransaction tran = conn.BeginTransaction(isolationLevel))
                using (SqlCommand cmd = conn.CreateCommand())
                {
                    cmd.Transaction = tran;
                    try
                    {
                        Log($"User A: BEGIN TRANSACTION");
                        cmd.CommandText = "SELECT salary FROM employees WHERE id = 2";

                        // User A reads 6000
                        decimal currentSalary = (decimal)cmd.ExecuteScalar();
                        Log($"User A reads a salary of {currentSalary}");

                        currentSalary += 1000;

                        Log($"User A calculates a new salary for 3 seconds...");
                        Thread.Sleep(3000);

                        cmd.CommandText = $"UPDATE employees SET salary = {currentSalary} WHERE id = 2";
                        cmd.ExecuteNonQuery();

                        tran.Commit();
                        Log($"User A: Updates salary to {currentSalary} and commits");
                    }
                    catch (Exception ex)
                    {
                        tran.Rollback();
                        Log("User A error: " + ex.Message);
                    }
                }
            }
        });

        Task taskB = Task.Run(() =>
        {
            Thread.Sleep(1000);

            using (SqlConnection conn = new SqlConnection(_connString))
            {
                conn.Open();
                using (SqlTransaction tran = conn.BeginTransaction(isolationLevel))
                using (SqlCommand cmd = conn.CreateCommand())
                {
                    cmd.Transaction = tran;
                    try
                    {
                        Log($"User B: BEGIN TRANSACTION");
                        cmd.CommandText = "SELECT salary FROM employees WHERE id = 2";

                        // User B reads 6000
                        decimal currentSalary = (decimal)cmd.ExecuteScalar();
                        Log($"User B reads a salary of {currentSalary}");

                        currentSalary += 500;

                        cmd.CommandText = $"UPDATE employees SET salary = {currentSalary} WHERE id = 2";
                        cmd.ExecuteNonQuery();

                        tran.Commit();
                        Log($"User B: Updates salary to {currentSalary} and commits");
                    }
                    catch (Exception ex)
                    {
                        tran.Rollback();
                        Log("User A error: " + ex.Message);
                    }
                }
            }
        });

        await Task.WhenAll(taskA, taskB);
        Log("--- TEST FINISHED ---");
        RefreshGrid();
    }

    private async void btnLostUpdate_Click(object sender, EventArgs e)
    {
        DisableButtons();
        rtbLog.Clear();

        // Problem: Read committed allows both users to read the exact same base value without locking it
        await RunLostUpdate(IsolationLevel.ReadCommitted);
        
        Log("Waiting 2 seconds before running the fix...");
        await Task.Delay(2000);

        // Fix: RepeatableRead requires a shared lock
        // This will cause a deadlock and protect the data
        await RunLostUpdate(IsolationLevel.RepeatableRead);
        
        EnableButtons();
    }

    private async Task RunDeadlock(bool useFix)
    {
        string mode = useFix ? "THE FIX (Ordered Locks)" : "THE PROBLEM";
        Log($"--- STARTING DEADLOCK TEST: {mode} ---");

        Task taskA = Task.Run(() =>
        {
            using (SqlConnection conn = new SqlConnection(_connString))
            {
                conn.Open();
                using (SqlTransaction tran = conn.BeginTransaction())
                using (SqlCommand cmd = conn.CreateCommand())
                {
                    cmd.Transaction = tran;
                    try
                    {
                        Log($"User A: BEGIN TRANSACTION");
                        Log("User A: Updating ID 2 salary");
                        cmd.CommandText = "UPDATE employees SET salary = 4000 WHERE id = 2";
                        cmd.ExecuteNonQuery();

                        Log("User A: Locked ID 1. Waiting 2 seconds...");
                        Thread.Sleep(2000);

                        Log("User A: Now trying to update ID 3...");
                        cmd.CommandText = "UPDATE employees SET salary = 4000.00 WHERE id = 3";
                        cmd.ExecuteNonQuery();

                        tran.Commit();
                        Log("User A: Successfully updated both and committed");
                    }
                    catch (Exception ex)
                    {
                        tran.Rollback();
                        Log("User A error: " + ex.Message);
                    }
                }
            }
        });
        
        Task taskB = Task.Run(() =>
        {
            using (SqlConnection conn = new SqlConnection(_connString))
            {
                conn.Open();
                using (SqlTransaction tran = conn.BeginTransaction())
                using (SqlCommand cmd = conn.CreateCommand())
                {
                    cmd.Transaction = tran;
                    try
                    {
                        Log($"User B: BEGIN TRANSACTION");

                        if (!useFix)
                        {
                            // Problem: User B locks id 3 first, causing a cross-lock with User A
                            Log("User B: Updating ID 3 salary");
                            cmd.CommandText = "UPDATE employees SET salary = 8000 WHERE id = 3";
                            cmd.ExecuteNonQuery();

                            Log("User B: Locked ID 3. Waiting 2 seconds...");
                            Thread.Sleep(2000);

                            Log("User B: Now trying to update ID 2...");
                            cmd.CommandText = "UPDATE employees SET salary = 8000.00 WHERE id = 2";
                            cmd.ExecuteNonQuery();
                        }
                        else
                        {
                            // Fix: User B respects the universal order and locks id 2 first
                            Log($"User B: BEGIN TRANSACTION");
                            Log("User B: Updating ID 2 salary");
                            cmd.CommandText = "UPDATE employees SET salary = 8000 WHERE id = 2";
                            cmd.ExecuteNonQuery();

                            Log("User B: Locked ID 1. Waiting 2 seconds...");
                            Thread.Sleep(2000);

                            Log("User B: Now trying to update ID 3...");
                            cmd.CommandText = "UPDATE employees SET salary = 8000.00 WHERE id = 3";
                            cmd.ExecuteNonQuery();
                            
                        }
                        
                        tran.Commit();
                        Log("User B: Successfully updated both and committed");
                    }
                    catch (Exception ex)
                    {
                        tran.Rollback();
                        Log("User B error: " + ex.Message);
                    }
                }
            }
        });

        await Task.WhenAll(taskA, taskB);
        Log("--- TEST FINISHED ---");
        RefreshGrid();
    }

    private async void btnDeadlock_Click(object sender, EventArgs e)
    {
        DisableButtons();
        rtbLog.Clear();

        // They lock rows in opposite orders (A locks 2 -> 3, B locks 3 -> 2)
        await RunDeadlock(false);

        Log("Waiting 2 seconds before running the fix...\n");
        await Task.Delay(2000);

        // Both transactions lock rows in the same order (2 -> 3)
        await RunDeadlock(true);
        
        EnableButtons();
    }

    private long RunSingleBatchTest(int approach, int nrInserts)
    {
        Stopwatch stopwatch = new Stopwatch();
        stopwatch.Start();

        using (SqlConnection conn = new SqlConnection(_connString))
        {
            conn.Open();
            // Auto-commit
            if (approach == 1)
            {
                for (int i = 0; i < nrInserts; ++i)
                {
                    using (SqlCommand cmd =
                           new SqlCommand("INSERT INTO employees (name, department_id, salary) VALUES (@name, 1, 3000)",
                               conn))
                    {
                        cmd.Parameters.Add("@name", SqlDbType.Text).Value = "BatchEmployee" + i;
                        cmd.ExecuteNonQuery();
                    }
                }
            }
            
            // Batch commits
            else if (approach == 2)
            {
                SqlTransaction tran = conn.BeginTransaction();
                for (int i = 0; i < nrInserts; ++i)
                {
                    using (SqlCommand cmd =
                           new SqlCommand("INSERT INTO employees (name, department_id, salary) VALUES (@name, 1, 3000)",
                               conn))
                    {
                        cmd.Transaction = tran;
                        cmd.Parameters.Add("@name", SqlDbType.Text).Value = "BatchEmployee" + i;
                        cmd.ExecuteNonQuery();
                    }
                    
                    // Every 100 inserts, commit and start a new transaction
                    if ((i + 1) % 100 == 0)
                    {
                        tran.Commit();
                        if (i < nrInserts - 1)
                            tran = conn.BeginTransaction();
                    }
                }
            }
            
            // Single Transaction
            else if (approach == 3)
            {
                using (SqlTransaction tran = conn.BeginTransaction())
                {
                    for (int i = 0; i < nrInserts; ++i)
                    {
                        using (SqlCommand cmd =
                               new SqlCommand(
                                   "INSERT INTO employees (name, department_id, salary) VALUES (@name, 1, 3000)",
                                   conn))
                        {
                            cmd.Transaction = tran;
                            cmd.Parameters.Add("@name", SqlDbType.Text).Value = "BatchEmployee" + i;
                            cmd.ExecuteNonQuery();
                        }
                    }
                    
                    tran.Commit();
                }
            }
        }
        stopwatch.Stop();
        return stopwatch.ElapsedMilliseconds;
    }

    private async void btnBatchTest_Click(object sender, EventArgs e)
    {
        DisableButtons();
        rtbLog.Clear();
        _chartPerformance.Series[0].Points.Clear();
        
        Log("--- STARTING BATCH PERFORMANCE TEST ---");

        long[] averages = new long[3];
        
        // Use Task.Run so the UI doesn't freeze
        await Task.Run(() =>
        {
            for (int approach = 1; approach <= 3; ++approach)
            {
                Log($"Running Approach {approach}...");
                long totalMs = 0;

                for (int run = 1; run <= 3; ++run)
                {
                    long timeTaken = RunSingleBatchTest(approach, 5000);
                    CleanupBatchData();
                    Log($"  -> Run {run}: {timeTaken} ms");
                    totalMs += timeTaken;
                }

                averages[approach - 1] = totalMs / 3;
                Log($"==> APPROACH {approach} AVERAGE: {averages[approach - 1]} ms\n");
            }
        });
        
        Log("--- TEST COMPLETE! ---");
        
        // Add the data to the chart
        _chartPerformance.Series[0].Points.AddXY(1, averages[0]);
        _chartPerformance.Series[0].Points.AddXY(2, averages[1]);
        _chartPerformance.Series[0].Points.AddXY(3, averages[2]);
        
        // Set the text labels at the bottom of each column
        _chartPerformance.Series[0].Points[0].AxisLabel = "1. Auto-Commit";
        _chartPerformance.Series[0].Points[1].AxisLabel = "2. Commit per 100";
        _chartPerformance.Series[0].Points[2].AxisLabel = "3. Single Commit";
        
        RefreshGrid();
        EnableButtons();
    }
}