using System;
using System.Windows;
using System.Windows.Controls;
using System.Windows.Input;
using System.Windows.Media;
using LibVLCSharp.Shared;

namespace CineramaTV;

public partial class MainWindow : Window
{
    private readonly LibVLC _libVlc;
    private readonly MediaPlayer _player;
    private int _channel = 1;
    private string _digits = "";

    public MainWindow()
    {
        InitializeComponent();
        _libVlc = new LibVLC();
        _player = new MediaPlayer(_libVlc);
        Video.MediaPlayer = _player;
        Loaded += (_, _) => Tune(1);
    }

    private void Tune(int number)
    {
        _channel = Math.Max(1, number);
        ChannelLabel.Text = $"CH {_channel}";
        var stream = 1000 + _channel;
        var url = $"https://stream2.cinerama.uz/{stream}/tracks-v1a1/mono.m3u8";
        using var media = new Media(_libVlc, new Uri(url));
        _player.Play(media);
    }

    private void ShowPad()
    {
        _digits = "";
        NumberText.Text = "Kanal: ";
        NumberPanel.Visibility = Visibility.Visible;
    }

    private void AddDigit(string digit)
    {
        if (_digits.Length < 4) _digits += digit;
        NumberText.Text = "Kanal: " + _digits;
    }

    private void Commit()
    {
        if (int.TryParse(_digits, out var n) && n > 0) Tune(n);
        NumberPanel.Visibility = Visibility.Collapsed;
        Focus();
    }

    private void Window_KeyDown(object sender, KeyEventArgs e)
    {
        if (NumberPanel.Visibility == Visibility.Visible)
        {
            if (e.Key == Key.Enter) { Commit(); e.Handled = true; return; }
            if (e.Key == Key.Escape) { NumberPanel.Visibility = Visibility.Collapsed; e.Handled = true; return; }
            if (e.Key == Key.Back) { _digits = _digits.Length > 0 ? _digits[..^1] : ""; NumberText.Text = "Kanal: " + _digits; e.Handled = true; return; }
            if (e.Key >= Key.D0 && e.Key <= Key.D9) { AddDigit(((int)e.Key - (int)Key.D0).ToString()); e.Handled = true; return; }
            if (e.Key >= Key.NumPad0 && e.Key <= Key.NumPad9) { AddDigit(((int)e.Key - (int)Key.NumPad0).ToString()); e.Handled = true; return; }
            return;
        }
        if (e.Key >= Key.D0 && e.Key <= Key.D9) { AddDigit(((int)e.Key - (int)Key.D0).ToString()); if (_digits.Length == 4) Commit(); e.Handled = true; }
        else if (e.Key >= Key.NumPad0 && e.Key <= Key.NumPad9) { AddDigit(((int)e.Key - (int)Key.NumPad0).ToString()); if (_digits.Length == 4) Commit(); e.Handled = true; }
        else if (e.Key == Key.Enter) { ShowPad(); e.Handled = true; }
        else if (e.Key == Key.PageUp) { Tune(_channel + 1); e.Handled = true; }
        else if (e.Key == Key.PageDown) { Tune(Math.Max(1, _channel - 1)); e.Handled = true; }
        else if (e.Key == Key.Escape) { Close(); e.Handled = true; }
    }

    private void Digit_Click(object sender, RoutedEventArgs e) => AddDigit((string)((Button)sender).Content);
    private void Backspace_Click(object sender, RoutedEventArgs e)
    {
        _digits = _digits.Length > 0 ? _digits[..^1] : "";
        NumberText.Text = "Kanal: " + _digits;
    }
    private void Tune_Click(object sender, RoutedEventArgs e) => Commit();

    protected override void OnClosed(EventArgs e)
    {
        _player.Dispose();
        _libVlc.Dispose();
        base.OnClosed(e);
    }
}
