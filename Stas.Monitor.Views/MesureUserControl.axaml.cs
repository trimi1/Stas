using Avalonia;
using Avalonia.Controls;
using Avalonia.Markup.Xaml;
using Stas.Monitor.Presentations;

namespace Stas.Monitor.Views;

public partial class MesureUserControl : UserControl
{
  public MesureUserControl(MesureViewModel mesureViewModel)
  {
    InitializeComponent();
    DataContext = mesureViewModel;
  }
  
  
}