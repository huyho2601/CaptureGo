package capturego.model;

public class CaptureGoMove implements Move {

  private int index;
  private Mark mark;

  public CaptureGoMove(int index, Mark mark) {
    this.index = index;
    this.mark = mark;
  }

  @Override
  public int getIndex() {
    return index;
  }

  @Override
  public Mark getMark() {
    return mark;
  }

}
