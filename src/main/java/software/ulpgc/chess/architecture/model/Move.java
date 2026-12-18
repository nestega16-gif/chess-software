package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Square;

public record Move(Square from, Square to) {

    public boolean isStraight(){
        return isHorizontal() || isVertical();
    }

    public boolean isHorizontal(){
        return rankDifference() == 0;
    }

    public boolean isVertical(){
        return fileDifference() == 0;
    }

    public boolean isDiagonal(){
        return fileDistance() == rankDistance();
    }

    public boolean isLShape(){
        return fileDistance() * rankDistance() == 2; // 2x1 o 1x2
    }

    public boolean isDoubleStep() {
        return fileDifference() == 0 && rankDistance() == 2;
    }

    public boolean isSingleStep() {
        return fileDistance() <=1 && rankDistance() <=1;
    }

    public boolean isSingleStepUpwards(){
        return fileDifference() == 0 && rankDifference() == 1;
    }

    public boolean isSingleStepDownwards(){
        return fileDifference() == 0 && rankDifference() == -1;
    }

    public boolean isDoubleStepUpwards(){
        return fileDifference() == 0 && rankDifference() == 2;
    }

    public boolean isDoubleStepDownwards(){
        return fileDifference() == 0 && rankDifference() == -2;
    }

    public boolean isDiagonalSingleStepUpwards(){
        return fileDistance() == 1 && rankDifference() == 1;
    }

    public boolean isDiagonalSingleStepDownwards(){
        return fileDistance() == 1 && rankDifference() == -1;
    }

    public int fileDistance(){
        return Math.abs(fileDifference());
    }

    public int fileDifference(){
        return to.file().getValue() - from.file().getValue();
    }

    public int rankDistance(){
        return Math.abs(rankDifference());
    }
    public int rankDifference(){
        return to.rank().getValue() - from.rank().getValue();
    }

}
