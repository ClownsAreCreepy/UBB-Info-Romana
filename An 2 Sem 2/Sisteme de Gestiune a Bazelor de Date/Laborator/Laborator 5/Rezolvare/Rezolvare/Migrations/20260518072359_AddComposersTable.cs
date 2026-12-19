using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

namespace Rezolvare.Migrations
{
    /// <inheritdoc />
    public partial class AddComposersTable : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.AddColumn<int>(
                name: "id_composer",
                table: "Movies",
                type: "int",
                nullable: true);

            migrationBuilder.CreateTable(
                name: "Composers",
                columns: table => new
                {
                    id = table.Column<int>(type: "int", nullable: false)
                        .Annotation("SqlServer:Identity", "1, 1"),
                    name = table.Column<string>(type: "nvarchar(50)", maxLength: 50, nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_Composers", x => x.id);
                });

            migrationBuilder.CreateIndex(
                name: "IX_Movies_id_composer",
                table: "Movies",
                column: "id_composer");

            migrationBuilder.AddForeignKey(
                name: "FK_Movies_Composers_id_composer",
                table: "Movies",
                column: "id_composer",
                principalTable: "Composers",
                principalColumn: "id",
                onDelete: ReferentialAction.SetNull);
        }

        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DropForeignKey(
                name: "FK_Movies_Composers_id_composer",
                table: "Movies");

            migrationBuilder.DropTable(
                name: "Composers");

            migrationBuilder.DropIndex(
                name: "IX_Movies_id_composer",
                table: "Movies");

            migrationBuilder.DropColumn(
                name: "id_composer",
                table: "Movies");
        }
    }
}
