package com.chunkzero.example.lobby

import com.chunkzero.chunk.runtime.Component
import com.chunkzero.example.golf.Course
import com.chunkzero.example.world.Marks

@Component(Component.Scope.PROCESS)
fun clubhouse(): Course = Course.from(Marks.read("clubhouse"))
