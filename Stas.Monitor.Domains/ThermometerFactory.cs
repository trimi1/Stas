namespace Stas.Monitor.Domains;

//TODO : FAIRE LES TESTS EN INTEGRATION ET ISOLATION (voir aquis 4 et 5) Bien plus important qu'implémenté le Design Pattern (donc laisse ça en suspend)

public class ThermometerFactory
{
  Configuration _configuration;//voir si faut utiliser un enum à la place
  
  public ThermometerFactory()
  {
  }

  public Configuration CreateConfiguration() 
  {
    return _configuration;
  }
}