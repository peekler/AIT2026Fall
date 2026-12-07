//
//  TimeUIView.swift
//  iOSFirstDemo
//
//  Created by Peter Ekler on 2026. 12. 07..
//

import SwiftUI

struct TimeUIView: View {
    @State private var currentTime: String = ""
    
    var body: some View {
        VStack {
            Text("Time: \(currentTime)")
                .font(.largeTitle)
                .padding()
            Button("Show time") {
                currentTime = "\(Date().description)"
            }
        }
        .padding()
    }
}

#Preview {
    TimeUIView()
}
