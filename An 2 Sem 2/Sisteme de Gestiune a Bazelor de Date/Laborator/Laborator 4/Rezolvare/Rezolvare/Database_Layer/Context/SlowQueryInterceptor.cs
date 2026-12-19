using Microsoft.EntityFrameworkCore.Diagnostics;
using System.Data.Common;

namespace Rezolvare.Database_Layer.Context;


public class SlowQueryInterceptor : DbCommandInterceptor
{
    private const int SlowQueryThresholdMs = 100;

    // This triggers after any select query
    public override DbDataReader ReaderExecuted(DbCommand command, CommandExecutedEventData eventData, DbDataReader result)
    {
        if (eventData.Duration.TotalMilliseconds > SlowQueryThresholdMs)
        {
            LogSlowQuery(command.CommandText, eventData.Duration.TotalMilliseconds);
        }
        return base.ReaderExecuted(command, eventData, result);
    }
    
    // This triggers after any update, insert or delete
    public override int NonQueryExecuted(DbCommand command, CommandExecutedEventData eventData, int result)
    {
        if (eventData.Duration.TotalMilliseconds > SlowQueryThresholdMs)
        {
            LogSlowQuery(command.CommandText, eventData.Duration.TotalMilliseconds);
        }
        return base.NonQueryExecuted(command, eventData, result);
    }

    private void LogSlowQuery(string sql, double duration)
    {
        string logMessage =
            $"[WARNING] Slow Query Detected ({duration} ms):\n{sql}\n-------------------------------\n";

        Console.ForegroundColor = ConsoleColor.Red;
        Console.WriteLine(logMessage);
        Console.ResetColor();

        try
        {
            string desktopPath = Environment.GetFolderPath(Environment.SpecialFolder.Desktop);
            string filePath = Path.Combine(desktopPath, "DB_Metrics.txt");
            File.AppendAllText(filePath, $"{DateTime.Now}: {logMessage}");
        }
        catch (Exception ex)
        {
        }
    }
}