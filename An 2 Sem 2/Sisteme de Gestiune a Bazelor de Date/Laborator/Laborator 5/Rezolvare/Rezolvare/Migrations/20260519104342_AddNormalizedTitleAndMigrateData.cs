using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

namespace Rezolvare.Migrations
{
    /// <inheritdoc />
    public partial class AddNormalizedTitleAndMigrateData : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.AddColumn<string>(
                name: "NormalizedTitle",
                table: "Movies",
                type: "nvarchar(max)",
                nullable: true);
            
            // Copy data between columns and convert to uppercase
            migrationBuilder.Sql("UPDATE Movies SET NormalizedTitle = UPPER(title);");
        }

        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DropColumn(
                name: "NormalizedTitle",
                table: "Movies");
        }
    }
}
