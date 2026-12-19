using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

namespace Rezolvare.Migrations
{
    /// <inheritdoc />
    public partial class SeedComposersAndMoviesData : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.InsertData(
                table: "Composers",
                columns: new[] { "id", "name" },
                values: new object[,]
                {
                    { 1, "Hans Zimmer" },
                    { 2, "Mark Ronson" }
                });

            migrationBuilder.Sql("UPDATE Movies SET id_composer = 1 WHERE id IN (1, 2);");
            migrationBuilder.Sql("UPDATE Movies SET id_composer = 2 WHERE id = 3;");
        }

        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.Sql("UPDATE Movies SET id_composer = NULL;")
                ;
            migrationBuilder.DeleteData(table: "Composers", keyColumn: "id", keyValues: new object[] { 1, 2 });
        }
    }
}
