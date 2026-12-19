namespace Rezolvare;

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
        btnDirtyRead = new System.Windows.Forms.Button();
        btnNonRepeatable = new System.Windows.Forms.Button();
        btnPhantomRead = new System.Windows.Forms.Button();
        btnLostUpdate = new System.Windows.Forms.Button();
        btnDeadlock = new System.Windows.Forms.Button();
        btnBatchTest = new System.Windows.Forms.Button();
        rtbLog = new System.Windows.Forms.RichTextBox();
        dgvEmployees = new System.Windows.Forms.DataGridView();
        ((System.ComponentModel.ISupportInitialize)dgvEmployees).BeginInit();
        SuspendLayout();
        // 
        // btnDirtyRead
        // 
        btnDirtyRead.Location = new System.Drawing.Point(209, 74);
        btnDirtyRead.Name = "btnDirtyRead";
        btnDirtyRead.Size = new System.Drawing.Size(133, 28);
        btnDirtyRead.TabIndex = 0;
        btnDirtyRead.Text = "Dirty Read";
        btnDirtyRead.UseVisualStyleBackColor = true;
        btnDirtyRead.Click += btnDirtyRead_Click;
        // 
        // btnNonRepeatable
        // 
        btnNonRepeatable.Location = new System.Drawing.Point(209, 108);
        btnNonRepeatable.Name = "btnNonRepeatable";
        btnNonRepeatable.Size = new System.Drawing.Size(133, 28);
        btnNonRepeatable.TabIndex = 1;
        btnNonRepeatable.Text = "Non-Repeatable Read";
        btnNonRepeatable.UseVisualStyleBackColor = true;
        btnNonRepeatable.Click += btnNonRepeatable_Click;
        // 
        // btnPhantomRead
        // 
        btnPhantomRead.Location = new System.Drawing.Point(209, 142);
        btnPhantomRead.Name = "btnPhantomRead";
        btnPhantomRead.Size = new System.Drawing.Size(133, 28);
        btnPhantomRead.TabIndex = 2;
        btnPhantomRead.Text = "Phantom Read";
        btnPhantomRead.UseVisualStyleBackColor = true;
        btnPhantomRead.Click += btnPhantomRead_Click;
        // 
        // btnLostUpdate
        // 
        btnLostUpdate.Location = new System.Drawing.Point(209, 176);
        btnLostUpdate.Name = "btnLostUpdate";
        btnLostUpdate.Size = new System.Drawing.Size(133, 28);
        btnLostUpdate.TabIndex = 3;
        btnLostUpdate.Text = "Lost Update";
        btnLostUpdate.UseVisualStyleBackColor = true;
        btnLostUpdate.Click += btnLostUpdate_Click;
        // 
        // btnDeadlock
        // 
        btnDeadlock.Location = new System.Drawing.Point(209, 210);
        btnDeadlock.Name = "btnDeadlock";
        btnDeadlock.Size = new System.Drawing.Size(133, 28);
        btnDeadlock.TabIndex = 4;
        btnDeadlock.Text = "Deadlock";
        btnDeadlock.UseVisualStyleBackColor = true;
        btnDeadlock.Click += btnDeadlock_Click;
        // 
        // btnBatchTest
        // 
        btnBatchTest.Location = new System.Drawing.Point(209, 244);
        btnBatchTest.Name = "btnBatchTest";
        btnBatchTest.Size = new System.Drawing.Size(133, 28);
        btnBatchTest.TabIndex = 5;
        btnBatchTest.Text = "Batch";
        btnBatchTest.UseVisualStyleBackColor = true;
        btnBatchTest.Click += btnBatchTest_Click;
        // 
        // rtbLog
        // 
        rtbLog.Location = new System.Drawing.Point(12, 362);
        rtbLog.Name = "rtbLog";
        rtbLog.Size = new System.Drawing.Size(541, 389);
        rtbLog.TabIndex = 6;
        rtbLog.Text = "";
        // 
        // dgvEmployees
        // 
        dgvEmployees.ColumnHeadersHeightSizeMode = System.Windows.Forms.DataGridViewColumnHeadersHeightSizeMode.AutoSize;
        dgvEmployees.Location = new System.Drawing.Point(579, 26);
        dgvEmployees.Name = "dgvEmployees";
        dgvEmployees.Size = new System.Drawing.Size(462, 329);
        dgvEmployees.TabIndex = 7;
        dgvEmployees.Text = "dataGridView1";
        // 
        // Form1
        // 
        AutoScaleDimensions = new System.Drawing.SizeF(7F, 15F);
        AutoScaleMode = System.Windows.Forms.AutoScaleMode.Font;
        ClientSize = new System.Drawing.Size(1057, 763);
        Controls.Add(dgvEmployees);
        Controls.Add(rtbLog);
        Controls.Add(btnBatchTest);
        Controls.Add(btnDeadlock);
        Controls.Add(btnLostUpdate);
        Controls.Add(btnPhantomRead);
        Controls.Add(btnNonRepeatable);
        Controls.Add(btnDirtyRead);
        Text = "Form1";
        ((System.ComponentModel.ISupportInitialize)dgvEmployees).EndInit();
        ResumeLayout(false);
    }

    private System.Windows.Forms.DataGridView dgvEmployees;

    private System.Windows.Forms.RichTextBox rtbLog;

    private System.Windows.Forms.Button btnDirtyRead;
    private System.Windows.Forms.Button btnNonRepeatable;
    private System.Windows.Forms.Button btnPhantomRead;
    private System.Windows.Forms.Button btnLostUpdate;
    private System.Windows.Forms.Button btnDeadlock;
    private System.Windows.Forms.Button btnBatchTest;

    #endregion
}