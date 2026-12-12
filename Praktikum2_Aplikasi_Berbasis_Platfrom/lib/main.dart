import 'package:flutter/material.dart';

void main() {
  runApp(
    MaterialApp(
      home: Scaffold(
        appBar: AppBar(
          title: Text("Flutter Stack, ListView & GridView"),
          backgroundColor: Colors.blueAccent,
        ),
        body: Stack(
          children: <Widget>[
            Padding(
              padding: const EdgeInsets.all(8.0),
              child: Column(
                children: [
                  Expanded(
                    flex: 1,
                    child: ListView(
                      padding: const EdgeInsets.all(8),
                      children: <Widget>[
                        Container(
                          height: 50,
                          color: Colors.amber[600],
                          child: const Center(child: Text('Entry A')),
                        ),
                        SizedBox(height: 8),
                        Container(
                          height: 50,
                          color: Colors.amber[500],
                          child: const Center(child: Text('Entry B')),
                        ),
                        SizedBox(height: 8),
                        Container(
                          height: 50,
                          color: Colors.amber[100],
                          child: const Center(child: Text('Entry C')),
                        ),
                      ],
                    ),
                  ),
                  Expanded(
                    flex: 2,
                    child: GridView.count(
                      primary: false,
                      padding: const EdgeInsets.all(20),
                      crossAxisSpacing: 10,
                      mainAxisSpacing: 10,
                      crossAxisCount: 2,
                      children: <Widget>[
                        Container(
                          padding: const EdgeInsets.all(8),
                          child: Center(
                            child: Text("He'd have you all unravel at the"),
                          ),
                          color: Colors.red,
                        ),
                        Container(
                          padding: const EdgeInsets.all(8),
                          child: Center(child: Text("Heed not the rabble")),
                          color: Colors.yellow,
                        ),
                        Container(
                          padding: const EdgeInsets.all(8),
                          child: Center(
                            child: Text("Sound of screams but the"),
                          ),
                          color: Colors.green,
                        ),
                        Container(
                          padding: const EdgeInsets.all(8),
                          child: Center(child: Text("Who scream")),
                          color: Colors.blue,
                        ),
                        Container(
                          padding: const EdgeInsets.all(8),
                          child: Center(child: Text("Revolution is coming...")),
                          color: Colors.pink,
                        ),
                        Container(
                          padding: const EdgeInsets.all(8),
                          child: Center(child: Text("Revolution, they...")),
                          color: Colors.teal.shade600,
                        ),
                      ],
                    ),
                  ),
                ],
              ),
            ),
            Center(
              child: SizedBox(
                width: 250,
                height: 250,
                child: Stack(
                  children: <Widget>[
                    Container(width: 250, height: 250, color: Colors.red),
                    Positioned(
                      top: 20,
                      left: 20,
                      child: Container(
                        width: 200,
                        height: 200,
                        color: Colors.green,
                      ),
                    ),
                    Positioned(
                      top: 40,
                      left: 40,
                      child: Container(
                        width: 150,
                        height: 150,
                        color: Colors.blue,
                      ),
                    ),
                    // Container dengan efek gradasi dan teks di atasnya
                    Positioned(
                      bottom: 0,
                      left: 0,
                      right: 0,
                      child: Container(
                        padding: const EdgeInsets.all(5.0),
                        alignment: Alignment.bottomCenter,
                        decoration: BoxDecoration(
                          gradient: LinearGradient(
                            begin: Alignment.topCenter,
                            end: Alignment.bottomCenter,
                            colors: <Color>[
                              Colors.black.withAlpha(0),
                              Colors.black12,
                              Colors.black45,
                            ],
                          ),
                        ),
                        child: const Text(
                          'Foreground Text',
                          style: TextStyle(color: Colors.white, fontSize: 20.0),
                        ),
                      ),
                    ),
                  ],
                ),
              ),
            ),
          ],
        ),
      ),
    ),
  );
}
