using System.Data;
using Microsoft.Data.SqlClient;
namespace Filme;

public class DatabaseManager
{
    private readonly string connectionString =
        @"Data Source=localhost\SQLEXPRESS;Initial Catalog=Filme;Integrated Security=True;TrustServerCertificate=True;";

    // Table Getters
    public DataTable GetDirectors()
    {
        DataTable dataTable = new DataTable();
        
        using (SqlConnection connection = new SqlConnection(connectionString))
        {
            string query = "SELECT * FROM Directors";
            
            using (SqlCommand command = new SqlCommand(query, connection))
            using (SqlDataAdapter adapter = new SqlDataAdapter(command))
            {
                adapter.Fill(dataTable);
            }
        }
        
        return dataTable;
    }

    public DataTable GetMoviesByDirector(int directorId)
    {
        DataTable dataTable = new DataTable();

        using (SqlConnection connection = new SqlConnection(connectionString))
        {
            string query = "SELECT * FROM Movies WHERE id_director = @directorId";

            using (SqlCommand command = new SqlCommand(query, connection))
            {
                command.Parameters.Add("@directorId", SqlDbType.Int).Value = directorId;

                using (SqlDataAdapter adapter = new SqlDataAdapter(command))
                {
                    adapter.Fill(dataTable);
                }
            }
        }

        return dataTable;
    }
    
    // CRUD methods
    public void AddMovie(string title, int releaseYear, int directorId)
    {
        using (SqlConnection connection = new SqlConnection(connectionString))
        {
            string query =
                "INSERT INTO Movies (title, release_year, id_director) VALUES (@title, @releaseYear, @directorId)";

            using (SqlCommand command = new SqlCommand(query, connection))
            {
                command.Parameters.Add("@title", SqlDbType.NVarChar).Value = title;
                command.Parameters.Add("@releaseYear", SqlDbType.Int).Value = releaseYear;
                command.Parameters.Add("@directorId", SqlDbType.Int).Value = directorId;
                
                connection.Open();
                command.ExecuteNonQuery();
            }
        }
    }

    public void UpdateMovie(int movieId, string title, int releaseYear)
    {
        using (SqlConnection connection = new SqlConnection(connectionString))
        {
            string query =
                "UPDATE Movies SET title = @title, release_year = @releaseYear WHERE id = @movieId";

            using (SqlCommand command = new SqlCommand(query, connection))
            {
                command.Parameters.Add("@title", SqlDbType.NVarChar).Value = title;
                command.Parameters.Add("@releaseYear", SqlDbType.Int).Value = releaseYear;
                command.Parameters.Add("@movieId", SqlDbType.Int).Value = movieId;
                
                connection.Open();
                command.ExecuteNonQuery();
            }
        }
    }

    public void DeleteMovie(int movieId)
    {
        using (SqlConnection connection = new SqlConnection(connectionString))
        {
            string query = "DELETE FROM Movies WHERE id = @id";

            using (SqlCommand command = new SqlCommand(query, connection))
            {
                command.Parameters.Add("@id", SqlDbType.Int).Value = movieId;
                
                connection.Open();
                command.ExecuteNonQuery();
            }
        }
    }

    public DataTable SearchMovies(int directorId, string searchQuery)
    {
        DataTable dataTable = new DataTable();
        using (SqlConnection connection = new SqlConnection(connectionString))
        {
            string query = "SELECT * FROM Movies WHERE id_director = @directorId AND title LIKE @search";

            using (SqlCommand command = new SqlCommand(query, connection))
            {
                command.Parameters.Add("@directorId", SqlDbType.Int).Value = directorId;
                command.Parameters.AddWithValue("@search", "%" + searchQuery + "%");

                using (SqlDataAdapter adapter = new SqlDataAdapter(command))
                {
                    adapter.Fill(dataTable);
                }
            }
        }

        return dataTable;
    }
}