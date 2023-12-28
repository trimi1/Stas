namespace Stas.Monitor.Infrastructures;

public class MissingArgumentException : Exception
{
  public MissingArgumentException(string message) : base(message) { }
}

public class FileNotFoundException : Exception
{
  public FileNotFoundException(string message) : base(message) { }
}

public class MissingSectionException : Exception
{
  public MissingSectionException(string message) : base(message) { }
}

public class MissingPathException : Exception
{
  public MissingPathException(string message) : base(message) { }
}

/*public class FileCorruptedException : Exception
{
  public FileCorruptedException(string message) : base(message) { }
}*/

// public class WrongConnectionException : Exception
// {
//   public WrongConnectionException(string message) : base(message) { }
// }
