package in.ac.iitd.db362.operators;

import in.ac.iitd.db362.storage.Tuple;

import java.util.*;

/**
 * The join operator performs a Hash Join.
 * TODO: Implement the open(), next(), and close() methods.
 *
 * Do not change the constructor and member variables or getters
 * Do not remove logging! otherwise your test cases will fail!
 */
public class JoinOperator extends OperatorBase implements Operator {
    private Operator leftChild;
    private Operator rightChild;
    private JoinPredicate predicate;
    private int idx;
    private HashMap<Object,ArrayList<Tuple>> leftMap;
    Tuple rightNext;

    public JoinOperator(Operator leftChild, Operator rightChild, JoinPredicate predicate) {
        this.leftChild = leftChild;
        this.rightChild = rightChild;
        this.predicate = predicate;
    }

    @Override
    public void open() {
        // Do not remove logging--
        logger.trace("Open()");
        // ----------------------

        //TODO: Implement me!
        leftChild.open();
        rightChild.open();

        String leftCol;
        if(predicate instanceof EqualityJoinPredicate)
        {
            leftCol=((EqualityJoinPredicate) predicate).getLeftColumn();
        }
        else throw new RuntimeException("Join predicate not of equality tupe");
        leftMap=new HashMap<>();
        idx=0;
        Tuple leftNext=leftChild.next();
        while(leftNext!=null)
        {
            leftMap.putIfAbsent(leftNext.get(leftCol), new ArrayList<>());
            leftMap.get(leftNext.get(leftCol)).add(leftNext);
            leftNext=leftChild.next();
        }
        rightNext=null;
        // System.out.println("map is");
        // for(Object key:leftMap.keySet())
        // {
            // System.out.println("key "+key+" Value "+leftMap.get(key));
        // }
    }

    @Override
    public Tuple next() {
        // Do not remove logging--
        logger.trace("Next()");
        // ----------------------

        //TODO: Implement me!

        String rightCol=((EqualityJoinPredicate) predicate).getRightColumn();
        if(rightNext==null) rightNext=rightChild.next();
        if(rightNext==null)
        {
            // close();
            return null;
        }
        // if(rightNext!=null) System.out.println("right next is "+rightNext.getSchema()+" "+rightNext.getValues());
        // else System.out.println("right next is null");
        while(rightNext!=null && (!leftMap.containsKey(rightNext.get(rightCol))))
        {
            rightNext=rightChild.next();
            idx=0;
        }
        if(rightNext==null) return null;
        if(leftMap.containsKey(rightNext.get(rightCol)))
        {
            if(idx==leftMap.get(rightNext.get(rightCol)).size())
            {
                rightNext=rightChild.next();
                while(rightNext!=null && (!leftMap.containsKey(rightNext.get(rightCol))))
                {
                    rightNext=rightChild.next();
                }
                if(rightNext==null)
                {
                    // close();
                    return null;
                }
                idx=0;
            }
            // System.out.println("next right is \n"+rightNext.getSchema()+'\n'+rightNext.getValues());
            Tuple lefTuple=(leftMap.get(rightNext.get(rightCol))).get(idx++);
            Tuple rigTuple=rightNext;
            List<Object> vals=new ArrayList<>(lefTuple.getValues());
            vals.addAll(rigTuple.getValues());
            List<String> schemas=new ArrayList<>(lefTuple.getSchema());
            schemas.addAll(rigTuple.getSchema());

            Tuple ans=new Tuple(vals, schemas);
            return ans;
        }

        return null;

        // Remove me and return the next tuple
        // throw new RuntimeException("Method not yet implemented");
    }

    @Override
    public void close() {
        // Do not remove logging ---
        logger.trace("Close()");
        // ------------------------

        //TODO: Implement me!
        leftChild.close();
        rightChild.close();

    }


    // Do not remove these methods!
    public Operator getLeftChild() {
        return leftChild;
    }

    public Operator getRightChild() {
        return rightChild;
    }

    public JoinPredicate getPredicate() {
        return predicate;
    }
}
