namespace Rezolvare.UI_Layer;

partial class Form1
{
    /// <summary>
    ///  Required designer variable.
    /// </summary>
    private System.ComponentModel.IContainer components = null;

    /// <summary>
    ///  Clean up any resources being used.
    /// </summary>
    /// <param name="disposing">true if managed resources should be disposed; otherwise, false.</param>
    protected override void Dispose(bool disposing)
    {
        if (disposing && (components != null))
        {
            components.Dispose();
        }

        base.Dispose(disposing);
    }

    #region Windows Form Designer generated code

    /// <summary>
    /// Required method for Designer support - do not modify
    /// the contents of this method with the code editor.
    /// </summary>
    private void InitializeComponent()
    {
        dgvDirectors = new System.Windows.Forms.DataGridView();
        dgvMovies = new System.Windows.Forms.DataGridView();
        lblMovie = new System.Windows.Forms.Label();
        lblYear = new System.Windows.Forms.Label();
        txtYear = new System.Windows.Forms.TextBox();
        txtTitle = new System.Windows.Forms.TextBox();
        lblDirectors = new System.Windows.Forms.Label();
        btnLoad = new System.Windows.Forms.Button();
        btnAdd = new System.Windows.Forms.Button();
        btnUpdate = new System.Windows.Forms.Button();
        btnDelete = new System.Windows.Forms.Button();
        lblMovies = new System.Windows.Forms.Label();
        txtSearch = new System.Windows.Forms.TextBox();
        btnSearch = new System.Windows.Forms.Button();
        btnPool = new System.Windows.Forms.Button();
        btnLeak = new System.Windows.Forms.Button();
        btnEagerLoad = new System.Windows.Forms.Button();
        btnCompareSQL = new System.Windows.Forms.Button();
        ((System.ComponentModel.ISupportInitialize)dgvDirectors).BeginInit();
        ((System.ComponentModel.ISupportInitialize)dgvMovies).BeginInit();
        SuspendLayout();
        // 
        // dgvDirectors
        // 
        dgvDirectors.ColumnHeadersHeightSizeMode = System.Windows.Forms.DataGridViewColumnHeadersHeightSizeMode.AutoSize;
        dgvDirectors.Location = new System.Drawing.Point(35, 42);
        dgvDirectors.Name = "dgvDirectors";
        dgvDirectors.ReadOnly = true;
        dgvDirectors.SelectionMode = System.Windows.Forms.DataGridViewSelectionMode.FullRowSelect;
        dgvDirectors.Size = new System.Drawing.Size(313, 463);
        dgvDirectors.TabIndex = 0;
        dgvDirectors.Text = "dataGridView1";
        dgvDirectors.SelectionChanged += dgvDirectors_SelectionChanged;
        // 
        // dgvMovies
        // 
        dgvMovies.ColumnHeadersHeightSizeMode = System.Windows.Forms.DataGridViewColumnHeadersHeightSizeMode.AutoSize;
        dgvMovies.Location = new System.Drawing.Point(514, 42);
        dgvMovies.Name = "dgvMovies";
        dgvMovies.ReadOnly = true;
        dgvMovies.SelectionMode = System.Windows.Forms.DataGridViewSelectionMode.FullRowSelect;
        dgvMovies.Size = new System.Drawing.Size(313, 303);
        dgvMovies.TabIndex = 1;
        dgvMovies.Text = "dataGridView2";
        dgvMovies.SelectionChanged += dgvMovies_SelectionChanged;
        // 
        // lblMovie
        // 
        lblMovie.Location = new System.Drawing.Point(540, 372);
        lblMovie.Name = "lblMovie";
        lblMovie.Size = new System.Drawing.Size(71, 20);
        lblMovie.TabIndex = 2;
        lblMovie.Text = "Movie Title";
        // 
        // lblYear
        // 
        lblYear.Location = new System.Drawing.Point(540, 406);
        lblYear.Name = "lblYear";
        lblYear.Size = new System.Drawing.Size(71, 18);
        lblYear.TabIndex = 3;
        lblYear.Text = "Release Year";
        // 
        // txtYear
        // 
        txtYear.Location = new System.Drawing.Point(617, 403);
        txtYear.Name = "txtYear";
        txtYear.Size = new System.Drawing.Size(56, 23);
        txtYear.TabIndex = 6;
        // 
        // txtTitle
        // 
        txtTitle.Location = new System.Drawing.Point(617, 369);
        txtTitle.Name = "txtTitle";
        txtTitle.Size = new System.Drawing.Size(135, 23);
        txtTitle.TabIndex = 7;
        txtTitle.TextChanged += txtTitle_TextChanged;
        // 
        // lblDirectors
        // 
        lblDirectors.Font = new System.Drawing.Font("Segoe UI", 15F, System.Drawing.FontStyle.Bold);
        lblDirectors.Location = new System.Drawing.Point(136, 9);
        lblDirectors.Name = "lblDirectors";
        lblDirectors.Size = new System.Drawing.Size(101, 30);
        lblDirectors.TabIndex = 8;
        lblDirectors.Text = "Directors";
        lblDirectors.TextAlign = System.Drawing.ContentAlignment.MiddleCenter;
        // 
        // btnLoad
        // 
        btnLoad.Location = new System.Drawing.Point(159, 516);
        btnLoad.Name = "btnLoad";
        btnLoad.Size = new System.Drawing.Size(60, 21);
        btnLoad.TabIndex = 10;
        btnLoad.Text = "Refresh";
        btnLoad.UseVisualStyleBackColor = true;
        btnLoad.Click += btnRefresh_Click;
        // 
        // btnAdd
        // 
        btnAdd.Location = new System.Drawing.Point(514, 459);
        btnAdd.Name = "btnAdd";
        btnAdd.Size = new System.Drawing.Size(60, 21);
        btnAdd.TabIndex = 11;
        btnAdd.Text = "Add";
        btnAdd.UseVisualStyleBackColor = true;
        btnAdd.Click += btnAdd_Click;
        // 
        // btnUpdate
        // 
        btnUpdate.Location = new System.Drawing.Point(647, 459);
        btnUpdate.Name = "btnUpdate";
        btnUpdate.Size = new System.Drawing.Size(60, 21);
        btnUpdate.TabIndex = 12;
        btnUpdate.Text = "Update";
        btnUpdate.UseVisualStyleBackColor = true;
        btnUpdate.Click += btnUpdate_Click;
        // 
        // btnDelete
        // 
        btnDelete.Location = new System.Drawing.Point(767, 459);
        btnDelete.Name = "btnDelete";
        btnDelete.Size = new System.Drawing.Size(60, 21);
        btnDelete.TabIndex = 13;
        btnDelete.Text = "Delete";
        btnDelete.UseVisualStyleBackColor = true;
        btnDelete.Click += btnDelete_Click;
        // 
        // lblMovies
        // 
        lblMovies.Font = new System.Drawing.Font("Segoe UI", 15F, System.Drawing.FontStyle.Bold);
        lblMovies.Location = new System.Drawing.Point(617, 9);
        lblMovies.Name = "lblMovies";
        lblMovies.Size = new System.Drawing.Size(101, 30);
        lblMovies.TabIndex = 14;
        lblMovies.Text = "Movies";
        lblMovies.TextAlign = System.Drawing.ContentAlignment.MiddleCenter;
        // 
        // txtSearch
        // 
        txtSearch.Location = new System.Drawing.Point(617, 516);
        txtSearch.Name = "txtSearch";
        txtSearch.Size = new System.Drawing.Size(135, 23);
        txtSearch.TabIndex = 15;
        txtSearch.TextChanged += txtSearch_TextChanged;
        // 
        // btnSearch
        // 
        btnSearch.Location = new System.Drawing.Point(540, 516);
        btnSearch.Name = "btnSearch";
        btnSearch.Size = new System.Drawing.Size(60, 21);
        btnSearch.TabIndex = 16;
        btnSearch.Text = "Search";
        btnSearch.UseVisualStyleBackColor = true;
        btnSearch.Click += btnSearch_Click;
        // 
        // btnPool
        // 
        btnPool.Location = new System.Drawing.Point(368, 42);
        btnPool.Name = "btnPool";
        btnPool.Size = new System.Drawing.Size(126, 26);
        btnPool.TabIndex = 17;
        btnPool.Text = "Connection Pooling";
        btnPool.UseVisualStyleBackColor = true;
        btnPool.Click += btnPool_Click;
        // 
        // btnLeak
        // 
        btnLeak.Location = new System.Drawing.Point(368, 74);
        btnLeak.Name = "btnLeak";
        btnLeak.Size = new System.Drawing.Size(126, 26);
        btnLeak.TabIndex = 18;
        btnLeak.Text = "Simulate Leaks";
        btnLeak.UseVisualStyleBackColor = true;
        btnLeak.Click += btnLeak_Click;
        // 
        // btnEagerLoad
        // 
        btnEagerLoad.Location = new System.Drawing.Point(368, 106);
        btnEagerLoad.Name = "btnEagerLoad";
        btnEagerLoad.Size = new System.Drawing.Size(126, 26);
        btnEagerLoad.TabIndex = 19;
        btnEagerLoad.Text = "Eager Load";
        btnEagerLoad.UseVisualStyleBackColor = true;
        btnEagerLoad.Click += btnEagerLoad_Click;
        // 
        // btnCompareSQL
        // 
        btnCompareSQL.Location = new System.Drawing.Point(368, 138);
        btnCompareSQL.Name = "btnCompareSQL";
        btnCompareSQL.Size = new System.Drawing.Size(126, 26);
        btnCompareSQL.TabIndex = 20;
        btnCompareSQL.Text = "SQL vs ORM";
        btnCompareSQL.UseVisualStyleBackColor = true;
        btnCompareSQL.Click += btnCompareSQL_Click;
        // 
        // Form1
        // 
        AutoScaleDimensions = new System.Drawing.SizeF(7F, 15F);
        AutoScaleMode = System.Windows.Forms.AutoScaleMode.Font;
        ClientSize = new System.Drawing.Size(867, 549);
        Controls.Add(btnCompareSQL);
        Controls.Add(btnEagerLoad);
        Controls.Add(btnLeak);
        Controls.Add(btnPool);
        Controls.Add(btnSearch);
        Controls.Add(txtSearch);
        Controls.Add(lblMovies);
        Controls.Add(btnDelete);
        Controls.Add(btnUpdate);
        Controls.Add(btnAdd);
        Controls.Add(btnLoad);
        Controls.Add(lblDirectors);
        Controls.Add(txtTitle);
        Controls.Add(txtYear);
        Controls.Add(lblYear);
        Controls.Add(lblMovie);
        Controls.Add(dgvMovies);
        Controls.Add(dgvDirectors);
        Text = "Laborator 3";
        ((System.ComponentModel.ISupportInitialize)dgvDirectors).EndInit();
        ((System.ComponentModel.ISupportInitialize)dgvMovies).EndInit();
        ResumeLayout(false);
        PerformLayout();
    }

    private System.Windows.Forms.Button btnCompareSQL;

    private System.Windows.Forms.Button btnEagerLoad;

    private System.Windows.Forms.Button btnPool;
    private System.Windows.Forms.Button btnLeak;

    private System.Windows.Forms.Button btnSearch;

    private System.Windows.Forms.TextBox txtSearch;

    private System.Windows.Forms.Label lblMovies;

    private System.Windows.Forms.Button btnLoad;
    private System.Windows.Forms.Button btnAdd;
    private System.Windows.Forms.Button btnUpdate;
    private System.Windows.Forms.Button btnDelete;

    private System.Windows.Forms.Label lblDirectors;

    private System.Windows.Forms.TextBox txtTitle;

    private System.Windows.Forms.TextBox txtYear;

    private System.Windows.Forms.Label lblYear;

    private System.Windows.Forms.Label lblMovie;

    private System.Windows.Forms.DataGridView dgvDirectors;
    private System.Windows.Forms.DataGridView dgvMovies;

    #endregion
}