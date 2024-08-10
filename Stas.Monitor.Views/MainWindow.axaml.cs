using System;
using System.Collections.Generic;
using System.Linq;
using Stas.Monitor.Presentations;

using Avalonia.Controls;
using Avalonia.Interactivity;

namespace Stas.Monitor.Views;

public partial class MainWindow : Window, IMainView
{
    public MainWindow()
    {
        InitializeComponent();
    }

    public object DataContextProvider
    {
        get => DataContext;
        set => DataContext = value;
    }
}
