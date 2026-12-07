//
//  iOSFirstDemoApp.swift
//  iOSFirstDemo
//
//  Created by Peter Ekler on 2026. 12. 07..
//

import SwiftUI

@main
struct iOSFirstDemoApp: App {
    var body: some Scene {
        WindowGroup {
            //ContentView()
            //TimeUIView()
            NavigationView {
                TodoListView(viewModel: TodoListView.ViewModel(todos: []))
            }
        }
    }
}
