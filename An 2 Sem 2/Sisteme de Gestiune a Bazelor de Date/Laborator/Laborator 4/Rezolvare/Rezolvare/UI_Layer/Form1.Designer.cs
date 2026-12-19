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
        components = new System.ComponentModel.Container();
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
        btnNPlusOne = new System.Windows.Forms.Button();
        btnTestIndexes = new System.Windows.Forms.Button();
        btnPrev = new System.Windows.Forms.Button();
        btnNext = new System.Windows.Forms.Button();
        cmbPageSize = new System.Windows.Forms.ComboBox();
        lblPageInfo = new System.Windows.Forms.Label();
        lblTotal = new System.Windows.Forms.Label();
        togOffset = new System.Windows.Forms.RadioButton();
        togCursor = new System.Windows.Forms.RadioButton();
        lblPageSize = new System.Windows.Forms.Label();
        btnTestPagination = new System.Windows.Forms.Button();
        lblCacheMisses = new System.Windows.Forms.Label();
        lblCacheHits = new System.Windows.Forms.Label();
        btnTestCache = new System.Windows.Forms.Button();
        btnTestBulkOps = new System.Windows.Forms.Button();
        btnTestPrepared = new System.Windows.Forms.Button();
        lblDbStatus = new System.Windows.Forms.Label();
        tmrHealthCheck = new System.Windows.Forms.Timer(components);
        btnRunAllTests = new System.Windows.Forms.Button();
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
        dgvMovies.Size = new System.Drawing.Size(313, 272);
        dgvMovies.TabIndex = 1;
        dgvMovies.Text = "dataGridView2";
        dgvMovies.SelectionChanged += dgvMovies_SelectionChanged;
        // 
        // lblMovie
        // 
        lblMovie.Location = new System.Drawing.Point(540, 390);
        lblMovie.Name = "lblMovie";
        lblMovie.Size = new System.Drawing.Size(71, 20);
        lblMovie.TabIndex = 2;
        lblMovie.Text = "Movie Title";
        // 
        // lblYear
        // 
        lblYear.Location = new System.Drawing.Point(540, 424);
        lblYear.Name = "lblYear";
        lblYear.Size = new System.Drawing.Size(71, 18);
        lblYear.TabIndex = 3;
        lblYear.Text = "Release Year";
        // 
        // txtYear
        // 
        txtYear.Location = new System.Drawing.Point(617, 421);
        txtYear.Name = "txtYear";
        txtYear.Size = new System.Drawing.Size(56, 23);
        txtYear.TabIndex = 6;
        // 
        // txtTitle
        // 
        txtTitle.Location = new System.Drawing.Point(617, 387);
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
        btnLoad.Location = new System.Drawing.Point(288, 511);
        btnLoad.Name = "btnLoad";
        btnLoad.Size = new System.Drawing.Size(60, 21);
        btnLoad.TabIndex = 10;
        btnLoad.Text = "Refresh";
        btnLoad.UseVisualStyleBackColor = true;
        btnLoad.Click += btnRefresh_Click;
        // 
        // btnAdd
        // 
        btnAdd.Location = new System.Drawing.Point(514, 469);
        btnAdd.Name = "btnAdd";
        btnAdd.Size = new System.Drawing.Size(60, 21);
        btnAdd.TabIndex = 11;
        btnAdd.Text = "Add";
        btnAdd.UseVisualStyleBackColor = true;
        btnAdd.Click += btnAdd_Click;
        // 
        // btnUpdate
        // 
        btnUpdate.Location = new System.Drawing.Point(647, 469);
        btnUpdate.Name = "btnUpdate";
        btnUpdate.Size = new System.Drawing.Size(60, 21);
        btnUpdate.TabIndex = 12;
        btnUpdate.Text = "Update";
        btnUpdate.UseVisualStyleBackColor = true;
        btnUpdate.Click += btnUpdate_Click;
        // 
        // btnDelete
        // 
        btnDelete.Location = new System.Drawing.Point(767, 469);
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
        // btnNPlusOne
        // 
        btnNPlusOne.Location = new System.Drawing.Point(382, 42);
        btnNPlusOne.Name = "btnNPlusOne";
        btnNPlusOne.Size = new System.Drawing.Size(97, 24);
        btnNPlusOne.TabIndex = 17;
        btnNPlusOne.Text = "N+1 Problem";
        btnNPlusOne.UseVisualStyleBackColor = true;
        btnNPlusOne.Click += btnNPlusOne_Click;
        // 
        // btnTestIndexes
        // 
        btnTestIndexes.Location = new System.Drawing.Point(382, 69);
        btnTestIndexes.Name = "btnTestIndexes";
        btnTestIndexes.Size = new System.Drawing.Size(97, 24);
        btnTestIndexes.TabIndex = 18;
        btnTestIndexes.Text = "Test Indexes";
        btnTestIndexes.UseVisualStyleBackColor = true;
        btnTestIndexes.Click += btnTestIndexes_Click;
        // 
        // btnPrev
        // 
        btnPrev.Location = new System.Drawing.Point(514, 320);
        btnPrev.Name = "btnPrev";
        btnPrev.Size = new System.Drawing.Size(70, 21);
        btnPrev.TabIndex = 19;
        btnPrev.Text = "Previous";
        btnPrev.UseVisualStyleBackColor = true;
        btnPrev.Click += btnPrev_Click;
        // 
        // btnNext
        // 
        btnNext.Location = new System.Drawing.Point(590, 320);
        btnNext.Name = "btnNext";
        btnNext.Size = new System.Drawing.Size(70, 21);
        btnNext.TabIndex = 20;
        btnNext.Text = "Next";
        btnNext.UseVisualStyleBackColor = true;
        btnNext.Click += btnNext_Click;
        // 
        // cmbPageSize
        // 
        cmbPageSize.DropDownStyle = System.Windows.Forms.ComboBoxStyle.DropDownList;
        cmbPageSize.FormattingEnabled = true;
        cmbPageSize.Items.AddRange(new object[] { "10", "25", "50", "100" });
        cmbPageSize.Location = new System.Drawing.Point(758, 338);
        cmbPageSize.Name = "cmbPageSize";
        cmbPageSize.Size = new System.Drawing.Size(69, 23);
        cmbPageSize.TabIndex = 21;
        cmbPageSize.SelectedIndexChanged += cmbPageSize_SelectedIndexChanged;
        // 
        // lblPageInfo
        // 
        lblPageInfo.Location = new System.Drawing.Point(666, 323);
        lblPageInfo.Name = "lblPageInfo";
        lblPageInfo.Size = new System.Drawing.Size(86, 16);
        lblPageInfo.TabIndex = 23;
        lblPageInfo.Text = "Page:";
        // 
        // lblTotal
        // 
        lblTotal.Font = new System.Drawing.Font("Segoe UI", 9F, System.Drawing.FontStyle.Regular, System.Drawing.GraphicsUnit.Point, ((byte)0));
        lblTotal.Location = new System.Drawing.Point(709, 16);
        lblTotal.Name = "lblTotal";
        lblTotal.Size = new System.Drawing.Size(118, 23);
        lblTotal.TabIndex = 24;
        lblTotal.Text = "Total Movies: ";
        lblTotal.TextAlign = System.Drawing.ContentAlignment.MiddleLeft;
        // 
        // togOffset
        // 
        togOffset.Location = new System.Drawing.Point(514, 347);
        togOffset.Name = "togOffset";
        togOffset.Size = new System.Drawing.Size(74, 17);
        togOffset.TabIndex = 25;
        togOffset.TabStop = true;
        togOffset.Text = "Offset";
        togOffset.UseVisualStyleBackColor = true;
        // 
        // togCursor
        // 
        togCursor.Location = new System.Drawing.Point(590, 347);
        togCursor.Name = "togCursor";
        togCursor.Size = new System.Drawing.Size(74, 19);
        togCursor.TabIndex = 26;
        togCursor.TabStop = true;
        togCursor.Text = "Cursor";
        togCursor.UseVisualStyleBackColor = true;
        // 
        // lblPageSize
        // 
        lblPageSize.Location = new System.Drawing.Point(758, 320);
        lblPageSize.Name = "lblPageSize";
        lblPageSize.Size = new System.Drawing.Size(69, 16);
        lblPageSize.TabIndex = 29;
        lblPageSize.Text = "Page Size:";
        // 
        // btnTestPagination
        // 
        btnTestPagination.Location = new System.Drawing.Point(382, 96);
        btnTestPagination.Name = "btnTestPagination";
        btnTestPagination.Size = new System.Drawing.Size(97, 24);
        btnTestPagination.TabIndex = 30;
        btnTestPagination.Text = "Test Pagination";
        btnTestPagination.UseVisualStyleBackColor = true;
        btnTestPagination.Click += btnTestPagination_Click;
        // 
        // lblCacheMisses
        // 
        lblCacheMisses.Location = new System.Drawing.Point(354, 485);
        lblCacheMisses.Name = "lblCacheMisses";
        lblCacheMisses.Size = new System.Drawing.Size(125, 20);
        lblCacheMisses.TabIndex = 31;
        lblCacheMisses.Text = "Cache Misses:";
        // 
        // lblCacheHits
        // 
        lblCacheHits.Location = new System.Drawing.Point(354, 465);
        lblCacheHits.Name = "lblCacheHits";
        lblCacheHits.Size = new System.Drawing.Size(125, 20);
        lblCacheHits.TabIndex = 32;
        lblCacheHits.Text = "Cache Hits:";
        // 
        // btnTestCache
        // 
        btnTestCache.Location = new System.Drawing.Point(382, 126);
        btnTestCache.Name = "btnTestCache";
        btnTestCache.Size = new System.Drawing.Size(97, 24);
        btnTestCache.TabIndex = 33;
        btnTestCache.Text = "Test Caching";
        btnTestCache.UseVisualStyleBackColor = true;
        btnTestCache.Click += btnTestCache_Click;
        // 
        // btnTestBulkOps
        // 
        btnTestBulkOps.Location = new System.Drawing.Point(382, 156);
        btnTestBulkOps.Name = "btnTestBulkOps";
        btnTestBulkOps.Size = new System.Drawing.Size(97, 24);
        btnTestBulkOps.TabIndex = 34;
        btnTestBulkOps.Text = "Bulk Updates";
        btnTestBulkOps.UseVisualStyleBackColor = true;
        btnTestBulkOps.Click += btnTestBulkOps_Click;
        // 
        // btnTestPrepared
        // 
        btnTestPrepared.Location = new System.Drawing.Point(382, 186);
        btnTestPrepared.Name = "btnTestPrepared";
        btnTestPrepared.Size = new System.Drawing.Size(97, 24);
        btnTestPrepared.TabIndex = 35;
        btnTestPrepared.Text = "Test Prepared";
        btnTestPrepared.UseVisualStyleBackColor = true;
        btnTestPrepared.Click += btnTestPrepared_Click;
        // 
        // lblDbStatus
        // 
        lblDbStatus.Location = new System.Drawing.Point(12, 525);
        lblDbStatus.Name = "lblDbStatus";
        lblDbStatus.Size = new System.Drawing.Size(225, 20);
        lblDbStatus.TabIndex = 36;
        lblDbStatus.Text = "Checking for Database Status...";
        // 
        // tmrHealthCheck
        // 
        tmrHealthCheck.Interval = 500;
        tmrHealthCheck.Tick += tmrHealthCheck_Tick;
        // 
        // btnRunAllTests
        // 
        btnRunAllTests.Location = new System.Drawing.Point(382, 216);
        btnRunAllTests.Name = "btnRunAllTests";
        btnRunAllTests.Size = new System.Drawing.Size(97, 24);
        btnRunAllTests.TabIndex = 37;
        btnRunAllTests.Text = "Run All Tests";
        btnRunAllTests.UseVisualStyleBackColor = true;
        btnRunAllTests.Click += btnRunAllTests_Click;
        // 
        // Form1
        // 
        AutoScaleDimensions = new System.Drawing.SizeF(7F, 15F);
        AutoScaleMode = System.Windows.Forms.AutoScaleMode.Font;
        ClientSize = new System.Drawing.Size(864, 554);
        Controls.Add(btnRunAllTests);
        Controls.Add(lblDbStatus);
        Controls.Add(btnTestPrepared);
        Controls.Add(btnTestBulkOps);
        Controls.Add(btnTestCache);
        Controls.Add(lblCacheHits);
        Controls.Add(lblCacheMisses);
        Controls.Add(btnTestPagination);
        Controls.Add(lblPageSize);
        Controls.Add(togCursor);
        Controls.Add(togOffset);
        Controls.Add(lblTotal);
        Controls.Add(lblPageInfo);
        Controls.Add(cmbPageSize);
        Controls.Add(btnNext);
        Controls.Add(btnPrev);
        Controls.Add(btnTestIndexes);
        Controls.Add(btnNPlusOne);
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

    private System.Windows.Forms.Button btnRunAllTests;

    private System.Windows.Forms.Timer tmrHealthCheck;

    private System.Windows.Forms.Label lblDbStatus;

    private System.Windows.Forms.Button btnTestPrepared;

    private System.Windows.Forms.Button btnTestBulkOps;

    private System.Windows.Forms.Button btnTestCache;

    private System.Windows.Forms.Label lblCacheMisses;
    private System.Windows.Forms.Label lblCacheHits;

    private System.Windows.Forms.Button btnTestPagination;

    private System.Windows.Forms.Label lblPageSize;

    private System.Windows.Forms.RadioButton togOffset;
    private System.Windows.Forms.RadioButton togCursor;

    private System.Windows.Forms.Label lblPageInfo;

    private System.Windows.Forms.ComboBox cmbPageSize;
    private System.Windows.Forms.Label lblTotal;

    private System.Windows.Forms.Button btnPrev;
    private System.Windows.Forms.Button btnNext;

    private System.Windows.Forms.Button btnTestIndexes;

    private System.Windows.Forms.Button btnNPlusOne;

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