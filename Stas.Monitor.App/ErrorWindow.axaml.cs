using Avalonia;
using Avalonia.Controls;
using Avalonia.Interactivity;
using Avalonia.Markup.Xaml;

namespace Stas.Monitor.App;

public partial class ErrorWindow : Window
{
    private TextBlock _errorTextBlock;

    public ErrorWindow()
    {
        InitializeComponent();
        LocateControls();
    }

    private void LocateControls()
    {
        _errorTextBlock = this.FindControl<TextBlock>("ErrorTextBlock");
    }

    public void SetMessageError(string message)
    {
        _errorTextBlock.Text = message;
    }

    private void Exit(object? sender, RoutedEventArgs args)
    {
        System.Environment.Exit(0);
    }
}
