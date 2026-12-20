package src.combat;

public record MatchSnapshot(long tick,FrameState p1,FrameState p2,int hits1,int hits2,
                            MatchEngine.Outcome outcome,Beam.Notice beam1,Beam.Notice beam2) {}
